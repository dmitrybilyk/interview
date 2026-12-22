# Date and Time API (java.time)

It replaces `java.util.Date` and `Calendar`, which were mutable (and so not thread-safe), had months
starting at 0, and mixed up dates and times.

All new classes are **immutable and thread-safe**: methods like `plusDays` return a **new** object.

| Class | Holds | Example |
|---|---|---|
| `LocalDate` | date only | 2026-12-22 (a birthday) |
| `LocalTime` | time only | 09:30 (an opening hour) |
| `LocalDateTime` | date + time, **no zone** | 2026-12-22T09:30 |
| `ZonedDateTime` | date + time + zone | 2026-12-22T09:30+02:00[Europe/Kyiv] |
| `Instant` | a moment on the UTC timeline | for timestamps, logs, DB |
| `Duration` | time amount in seconds/nanos | 2h 30m (between times) |
| `Period` | date amount in years/months/days | 1 year 2 months (between dates) |
| `DateTimeFormatter` | format / parse, **thread-safe** | unlike the old `SimpleDateFormat` |

Rules of thumb:
- Store and send **`Instant`** (or UTC); convert to `ZonedDateTime` only to show it to a user.
- `LocalDateTime` is not a moment in time: "09:30" in Kyiv and in New York are different instants.
- `ChronoUnit.DAYS.between(a, b)` gives the number of days between two dates.

Demo: `DateTimeDemo`
