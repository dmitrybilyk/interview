"""
Car Price Tracker Bot — monitors carpricetracker.com (AutoTrader UK, prices in £).
Per-user filters: keyword + max price. Notifies when new matching listings appear.
"""

import json
import logging
import re
import threading
import time
from pathlib import Path
from urllib.parse import urlencode

import requests

logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s %(levelname)-7s %(message)s",
    datefmt="%H:%M:%S",
)
log = logging.getLogger("car_bot")

# ── Config ────────────────────────────────────────────────────────────────────
_DIR          = Path(__file__).parent
TOKEN_FILE    = _DIR / "token.txt"
GROQ_KEY_FILE = _DIR / "groq_key.txt"
SUBS_FILE     = _DIR / "subscribers.json"

SITE_URL     = "https://www.carpricetracker.com/"
POLL_SECONDS = 60
MAX_NOTIFY   = 5    # max notifications per poll cycle per user
MAX_SHOW     = 8    # max results for "Check Now"
GROQ_MODEL   = "qwen/qwen3-8b"

TOKEN    = TOKEN_FILE.read_text().strip() if TOKEN_FILE.exists() else ""
GROQ_KEY = GROQ_KEY_FILE.read_text().strip() if GROQ_KEY_FILE.exists() else ""
API      = f"https://api.telegram.org/bot{TOKEN}"

# ── Keyboard ──────────────────────────────────────────────────────────────────
BTN_CHECK    = "🔍 Перевірити"
BTN_SETTINGS = "⚙️ Налаштування"
BTN_PAUSE    = "⏸ Пауза"

MAIN_KB = {
    "keyboard": [
        [{"text": BTN_CHECK}, {"text": BTN_SETTINGS}],
        [{"text": BTN_PAUSE}],
    ],
    "resize_keyboard": True,
    "is_persistent": True,
}

# ── Telegram ──────────────────────────────────────────────────────────────────
def tg(method: str, **kwargs) -> dict:
    try:
        r = requests.post(f"{API}/{method}", json=kwargs, timeout=10)
        return r.json()
    except Exception as e:
        log.warning("tg %s: %s", method, e)
        return {}

def send(chat_id: int, text: str, **kwargs) -> None:
    kwargs.setdefault("parse_mode", "HTML")
    kwargs.setdefault("disable_web_page_preview", True)
    tg("sendMessage", chat_id=chat_id, text=text, **kwargs)

def answer_cb(cb_id: str, text: str = "") -> None:
    tg("answerCallbackQuery", callback_query_id=cb_id, text=text)

# ── Subscribers ───────────────────────────────────────────────────────────────
def load_subs() -> dict:
    if SUBS_FILE.exists():
        return json.loads(SUBS_FILE.read_text())
    return {}

def save_subs(subs: dict) -> None:
    SUBS_FILE.write_text(json.dumps(subs, ensure_ascii=False, indent=2))

def get_sub(chat_id: int) -> dict:
    return load_subs().get(str(chat_id), {})

def update_sub(chat_id: int, **fields) -> None:
    subs = load_subs()
    s = subs.setdefault(str(chat_id), {})
    s.update(fields)
    save_subs(subs)

# ── Car parsing ───────────────────────────────────────────────────────────────
def fetch_cars(keyword: str | None = None, max_price: int | None = None) -> list[dict]:
    # keyword is intentionally NOT passed to the URL — Groq always decides relevance
    params: dict = {"sort": "price_low"}
    if max_price:
        params["max_price"] = max_price
    url = SITE_URL + "?" + urlencode(params)
    try:
        r = requests.get(url, headers={"User-Agent": "Mozilla/5.0"}, timeout=15)
        r.raise_for_status()
        return parse_listings(r.text)
    except Exception as e:
        log.warning("fetch failed: %s", e)
        return []

def parse_listings(html: str) -> list[dict]:
    # Each car-list-row: aria-label gives title, checkbox value=ID,
    # "YEAR · X miles" and "£PRICE"
    car_re = re.compile(
        r'aria-label="View ([^"]+)".*?'          # 1: full title e.g. "2005 Vauxhall Astra"
        r'value="(\d+)".*?'                       # 2: car ID
        r'(\d{4})\s*·\s*([\d,]+)\s*miles.*?'     # 3: year, 4: mileage
        r'£([\d,]+)',                              # 5: price
        re.DOTALL,
    )
    seen_ids: set[str] = set()
    cars = []
    for m in car_re.finditer(html):
        car_id = m.group(2)
        if car_id in seen_ids:
            continue
        seen_ids.add(car_id)
        title   = m.group(1)        # "2005 Vauxhall Astra"
        year    = m.group(3)
        mileage = int(m.group(4).replace(",", ""))
        price   = int(m.group(5).replace(",", ""))
        cars.append({
            "id":      car_id,
            "title":   title,
            "year":    year,
            "mileage": mileage,
            "price":   price,
            "url":     f"{SITE_URL}car/{year.lower()}-{title.lower().replace(' ', '-')}-{car_id}/",
        })
    return cars

def format_car(car: dict) -> str:
    mileage = f"{car['mileage']:,} mi"
    return (
        f"🚗 <b>{car['title']}</b>\n"
        f"💷 £{car['price']:,}  ·  {mileage}\n"
        f"🔗 {SITE_URL}car/{car['id']}/"
    )

# ── Groq AI — smart match for complex queries (1 call per batch) ──────────────
def filter_cars(cars: list[dict], keyword: str | None) -> list[dict]:
    """One Groq call evaluates all cars against the keyword — always AI, never URL search."""
    if not keyword:
        return cars
    if not GROQ_KEY or not cars:
        return cars

    # Build numbered list for Groq
    lines = "\n".join(
        f"{i+1}. {c['title']} — {c['mileage']:,} mi — £{c['price']:,}"
        for i, c in enumerate(cars)
    )
    prompt = (
        f"The user is looking for: \"{keyword}\"\n\n"
        f"Cars:\n{lines}\n\n"
        "Reply with ONLY the numbers of cars that match what the user wants, "
        "comma-separated. If none match, reply with 0. No other text."
    )
    try:
        r = requests.post(
            "https://api.groq.com/openai/v1/chat/completions",
            headers={"Authorization": f"Bearer {GROQ_KEY}", "Content-Type": "application/json"},
            json={"model": GROQ_MODEL,
                  "messages": [{"role": "user", "content": prompt}],
                  "max_tokens": 50, "temperature": 0},
            timeout=10,
        )
        r.raise_for_status()
        resp = r.json()["choices"][0]["message"]["content"].strip()
        indices = {int(x.strip()) - 1 for x in re.findall(r'\d+', resp)
                   if x.strip().isdigit() and int(x.strip()) > 0}
        if not indices:
            return cars   # fallback: return all if Groq gives empty answer
        return [c for i, c in enumerate(cars) if i in indices]
    except Exception as e:
        log.warning("Groq batch: %s", e)
        return cars   # fallback on error

# ── Filters display ───────────────────────────────────────────────────────────
def fmt_filters(sub: dict) -> str:
    kw    = sub.get("keyword") or "не задано"
    price = sub.get("max_price")
    ps    = f"£{price:,}" if price else "не задано"
    act   = "✅ Активно" if sub.get("active", True) else "⏸ Призупинено"
    return (
        f"⚙️ <b>Налаштування</b>\n\n"
        f"Фільтр:     <b>{kw}</b>\n"
        f"Макс. ціна: <b>{ps}</b>\n"
        f"Статус:     {act}"
    )

def filters_kb(sub: dict) -> dict:
    active    = sub.get("active", True)
    pause_lbl = "⏸ Призупинити" if active else "▶️ Відновити"
    return {"inline_keyboard": [
        [{"text": "✏️ Змінити фільтр",    "callback_data": "cfg:keyword"}],
        [{"text": "💷 Змінити макс. ціну", "callback_data": "cfg:price"}],
        [{"text": "🗑 Скинути все",        "callback_data": "cfg:clear"}],
        [{"text": pause_lbl,               "callback_data": "cfg:toggle"}],
    ]}

# ── Monitor loop ──────────────────────────────────────────────────────────────
def monitor_loop() -> None:
    log.info("Monitor: polling carpricetracker.com every %ds", POLL_SECONDS)
    while True:
        time.sleep(POLL_SECONDS)
        subs    = load_subs()
        changed = False
        for chat_id_s, sub in subs.items():
            if not sub.get("active", True):
                continue
            keyword   = sub.get("keyword")
            max_price = sub.get("max_price")
            if not keyword and not max_price:
                continue

            cars = fetch_cars(keyword, max_price)
            cars = filter_cars(cars, keyword)
            if not cars:
                continue

            notified    = set(sub.get("notified_ids", []))
            initialized = sub.get("initialized", False)

            if not initialized:
                # First run: save existing matches silently, don't spam user
                sub["notified_ids"] = list(notified | {c["id"] for c in cars})
                sub["initialized"]  = True
                changed = True
                log.info("chat=%s initialized with %d existing cars", chat_id_s, len(cars))
                continue

            new_cars = [c for c in cars if c["id"] not in notified]
            if new_cars:
                for car in new_cars[:MAX_NOTIFY]:
                    send(int(chat_id_s), "🆕 <b>Нова пропозиція!</b>\n\n" + format_car(car))
                    notified.add(car["id"])
                    log.info("Notified %s: %s £%d", chat_id_s, car["title"], car["price"])
                sub["notified_ids"] = list(notified)[-1000:]
                changed = True

        if changed:
            save_subs(subs)

# ── Bot updates ───────────────────────────────────────────────────────────────
def _do_check(chat_id: int) -> None:
    sub       = get_sub(chat_id)
    keyword   = sub.get("keyword")
    max_price = sub.get("max_price")
    if not keyword and not max_price:
        send(chat_id, "Фільтри не встановлено. Натисни <b>⚙️ Налаштування</b>.")
        return
    send(chat_id, "🔍 Завантажую…")
    cars = fetch_cars(keyword, max_price)
    cars = filter_cars(cars, keyword)
    if not cars:
        send(chat_id, "😕 Відповідних авто не знайдено.")
        return
    total = len(cars)
    send(chat_id, f"Знайдено <b>{total}</b> авто. Показую топ {min(total, MAX_SHOW)} за ціною:")
    for car in cars[:MAX_SHOW]:
        send(chat_id, format_car(car))

def handle_update(update: dict) -> None:
    # ── Message ──────────────────────────────────────────────────────────────
    if msg := update.get("message"):
        chat_id = msg["chat"]["id"]
        text    = msg.get("text", "")

        # Головні кнопки завжди скидають активний step
        if text in (BTN_CHECK, BTN_SETTINGS, BTN_PAUSE) or text.startswith("/"):
            update_sub(chat_id, step=None)

        sub  = get_sub(chat_id)
        step = sub.get("step")

        # ── Setting flows (тільки якщо step активний і не кнопка) ───────────
        if step == "keyword" and text not in (BTN_CHECK, BTN_SETTINGS, BTN_PAUSE):
            if text.strip().lower() in ("пропустити", "skip", "-"):
                update_sub(chat_id, step=None, keyword=None, initialized=False)
                send(chat_id, "✅ Фільтр очищено.",
                     reply_markup=filters_kb(get_sub(chat_id)))
            else:
                update_sub(chat_id, step=None, keyword=text.strip(), initialized=False)
                sub = get_sub(chat_id)
                send(chat_id,
                     f"✅ Фільтр збережено: <b>{text.strip()}</b>",
                     reply_markup=filters_kb(sub))
            return

        if step == "price" and text not in (BTN_CHECK, BTN_SETTINGS, BTN_PAUSE):
            if text.strip().lower() in ("пропустити", "skip", "-"):
                update_sub(chat_id, step=None, max_price=None, initialized=False)
                send(chat_id, "✅ Обмеження ціни прибрано.",
                     reply_markup=filters_kb(get_sub(chat_id)))
            else:
                try:
                    price = int(text.strip().replace("£", "").replace(",", "").replace(" ", ""))
                    update_sub(chat_id, step=None, max_price=price, initialized=False)
                    send(chat_id,
                         f"✅ Макс. ціна збережена: <b>£{price:,}</b>",
                         reply_markup=filters_kb(get_sub(chat_id)))
                except ValueError:
                    send(chat_id, "⚠️ Введи тільки число, наприклад <code>5000</code>:")
            return

        # ── Команди і кнопки ─────────────────────────────────────────────────
        if text.startswith("/start"):
            update_sub(chat_id, active=True)
            send(chat_id,
                 "🚗 <b>Car Price Tracker Bot</b>\n\n"
                 "Слідкую за <a href='https://www.carpricetracker.com/'>carpricetracker.com</a> "
                 "(UK AutoTrader, ціни в <b>£</b>) і сповіщаю як тільки з'являється нова "
                 "пропозиція за твоїм фільтром.\n\n"
                 "Можна шукати <b>за назвою</b> (марка, модель, тип), "
                 "<b>за ціною</b>, або за обома.\n\n"
                 "Натисни <b>⚙️ Налаштування</b> щоб задати фільтри.",
                 reply_markup=MAIN_KB)

        elif text == BTN_CHECK:
            _do_check(chat_id)

        elif text == BTN_SETTINGS:
            sub = get_sub(chat_id)
            send(chat_id, fmt_filters(sub), reply_markup=filters_kb(sub))

        elif text == BTN_PAUSE:
            active = get_sub(chat_id).get("active", True)
            update_sub(chat_id, active=not active)
            msg_text = "⏸ Сповіщення призупинено." if active else "▶️ Сповіщення відновлено."
            send(chat_id, msg_text, reply_markup=MAIN_KB)

    # ── Callback ──────────────────────────────────────────────────────────────
    if cq := update.get("callback_query"):
        chat_id = cq["message"]["chat"]["id"]
        data    = cq.get("data", "")
        answer_cb(cq["id"])

        if data == "cfg:keyword":
            update_sub(chat_id, step="keyword")
            sub = get_sub(chat_id)
            kw  = sub.get("keyword") or "не задано"
            send(chat_id,
                 f"✏️ Поточний фільтр: <b>{kw}</b>\n\n"
                 "Введи новий фільтр — марка, модель, тип або будь-який опис "
                 "(напр. <code>BMW 3 Series</code>, <code>electric SUV</code>).\n"
                 "Або надішли <code>пропустити</code> щоб прибрати фільтр:")

        elif data == "cfg:price":
            update_sub(chat_id, step="price")
            sub   = get_sub(chat_id)
            price = sub.get("max_price")
            cur   = f"£{price:,}" if price else "не задано"
            send(chat_id,
                 f"💷 Поточна макс. ціна: <b>{cur}</b>\n\n"
                 "Введи максимальну ціну в £ (тільки цифри, напр. <code>5000</code>).\n"
                 "Або <code>пропустити</code> щоб прибрати обмеження:")

        elif data == "cfg:clear":
            update_sub(chat_id, keyword=None, max_price=None,
                       notified_ids=[], initialized=False, step=None)
            send(chat_id, "🗑 Всі фільтри скинуто.", reply_markup=filters_kb(get_sub(chat_id)))

        elif data == "cfg:toggle":
            sub     = get_sub(chat_id)
            new_val = not sub.get("active", True)
            update_sub(chat_id, active=new_val)
            status  = "▶️ Сповіщення відновлено." if new_val else "⏸ Сповіщення призупинено."
            send(chat_id, status, reply_markup=filters_kb(get_sub(chat_id)))

        elif data == "cfg:check":
            _do_check(chat_id)


def updates_loop() -> None:
    offset = 0
    log.info("Listening for Telegram updates…")
    while True:
        try:
            r = requests.post(f"{API}/getUpdates",
                              json={"offset": offset, "timeout": 30}, timeout=35)
            for upd in r.json().get("result", []):
                offset = upd["update_id"] + 1
                handle_update(upd)
        except Exception as e:
            log.warning("getUpdates: %s", e)
            time.sleep(5)


if __name__ == "__main__":
    if not TOKEN:
        print("Put your Telegram bot token in car_tracker_bot/token.txt")
    else:
        threading.Thread(target=monitor_loop, daemon=True).start()
        updates_loop()
