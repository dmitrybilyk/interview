# Rate limiting

Limits how many requests a client can send, e.g. 100 per minute. Extra requests get **429 Too Many Requests**.

**Why:** protection from attacks, bugs in clients, and one client using up everything.

| Algorithm | How it works | Note |
|---|---|---|
| **Fixed window** | a counter per minute | simple, but allows up to 2x the limit at the border of two windows |
| **Sliding window** | counts the last 60 seconds | accurate, needs more memory |
| **Token bucket** | a request takes a token, tokens come back at a constant speed | allows short bursts, **the most common** |
| **Leaky bucket** | a queue processed at a constant speed | no bursts at all |

**Where?** Usually in the API gateway. With several servers the counters must be **shared**, e.g. in Redis,
otherwise each server has its own limit.

Examples: `FixedWindowDemo`, `TokenBucketDemo`
