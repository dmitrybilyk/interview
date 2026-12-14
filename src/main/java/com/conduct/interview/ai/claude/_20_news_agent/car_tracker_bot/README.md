# Car Price Tracker Bot

Telegram bot [@CarPricesBot](https://t.me/CarPricesBot) that monitors car listings and notifies users when new matches appear.

## Data source

**[carpricetracker.com](https://www.carpricetracker.com/)** — tracks UK used car prices from AutoTrader UK.
- Prices in **£ (British pounds)**
- ~20,000+ listings, updated continuously
- Includes make, model, year, mileage, price history

## How it works

1. Every **60 seconds** the bot fetches the latest listings from carpricetracker.com
2. Each listing is evaluated by **Groq AI** (qwen model) against the user's keyword — the AI decides whether a car matches the intent, not a simple text search
3. If a new matching car appears (not seen before) → **instant Telegram notification**
4. Price filter (`max_price`) is applied server-side before the AI step

## AI filtering

- All fetched cars are sent to Groq in **one batch request** per cycle (not one per car)
- Groq evaluates each car title + mileage + price against the user's keyword
- Works for both simple queries ("BMW 3 Series") and natural language ("low mileage family SUV under 10k")
- Fallback: if Groq is unavailable, all cars are returned unfiltered

## Bot features

| Button | Action |
|---|---|
| 🔍 Check Now | Fetch and show current top matches immediately |
| ⚙️ Filters | Set keyword and/or max price (2-step flow) |
| 📋 My Filters | View current settings, change or clear |
| ⏸ Pause | Temporarily stop notifications |

## Filters

- **Keyword** — any text: make, model, body type, fuel type, etc. Evaluated by AI.
- **Max price** — numeric ceiling in £. Applied as a URL parameter (server-side).
- Both, either, or neither can be set. Without filters monitoring is inactive.

## Notification logic

- On first setup: existing matches are saved silently (no spam on start)
- New listings that match → notification with title, price, mileage, and link
- Max 5 notifications per cycle to avoid flooding
- Already-notified car IDs are stored per user (up to 1000 recent)

## Infrastructure

- Python 3.12, `requests` only (no heavy dependencies)
- Runs as `car-tracker-bot.service` on Oracle Cloud VM (`ubuntu@92.5.42.35`)
- Uses shared venv at `/opt/news-agent/venv`
- ~17 MB RAM

## Files

```
car_tracker_bot/
  bot.py            — main bot logic
  token.txt         — Telegram bot token (not in git)
  groq_key.txt      — Groq API key (not in git)
  subscribers.json  — per-user filters and state (not in git)
```

## Deploy

```bash
rsync -avz --exclude '__pycache__' --exclude '*.pyc' \
  car_tracker_bot/bot.py ubuntu@92.5.42.35:/opt/news-agent/car_tracker_bot/
ssh ubuntu@92.5.42.35 "sudo systemctl restart car-tracker-bot"
```
