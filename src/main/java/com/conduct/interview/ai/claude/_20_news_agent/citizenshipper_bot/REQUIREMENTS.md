# CitizenShipper / CentralDispatch Carrier Bot

Telegram bot for auto transport carriers — monitors load boards and notifies when good loads appear.

## Target sites

- **https://www.centraldispatch.com/** — the main US auto transport load board (paid subscription required). Carriers post available trucks, shippers post loads. This is the priority target.
- **https://citizenshipper.com/** — secondary/public site. City pages show example completed routes (not live listings). Requires no auth but data is historical, updates ~daily.

## CentralDispatch specifics

- Requires login (username + password)
- **2FA via email** — after password, a code is sent to the registered email
- Recommended auth approach: **Telegram-prompt** — bot asks user to paste the email code when session expires (every few weeks), no need to store email password on server
- Alternative: IMAP auto-read (fully autonomous but requires storing email credentials)
- After login, session cookies saved locally for reuse

## Desired functionality

- Monitor loads from specific **origin cities** (carrier's location / route)
- Filter by: origin city, destination city/state, vehicle type, min price, price-per-mile
- AI relevance filter (Groq) for natural-language queries: "SUV from Texas to Florida, min $600"
- Instant Telegram notification when a matching load appears
- "Check now" button to see current matches on demand
- Pause/resume monitoring

## Bot UX (planned)

- `/start` → welcome, show main keyboard
- 📍 Cities — set origin cities to monitor
- ⚙️ Filters — set destination, vehicle type, min price, keyword
- 🔍 Check now — fetch current matches immediately
- ⏸ Pause — stop notifications

## Infrastructure notes

- Python + `requests` (session-based, no Selenium needed if site doesn't use heavy JS for load data)
- Runs as systemd service on Oracle Cloud VM `ubuntu@92.5.42.35`
- Shared venv at `/opt/news-agent/venv`
- Credentials in `/opt/news-agent/centraldispatch_bot/` (not in git)

## Status

**On hold** — not yet implemented. Resume when ready.
