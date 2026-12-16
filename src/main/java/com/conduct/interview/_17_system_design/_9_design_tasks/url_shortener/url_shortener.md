# Design a URL shortener

### 1. Requirements
- long URL -> short URL, and the short URL redirects to the long one
- 10 million new links per day, 100 reads per write
- redirects must be fast, and links must not get lost

### 2. Estimates
- Writes: 10M / 100 000 s = **100 per second**
- Reads: **10 000 per second** -> we need a cache
- Storage: 10M x 500 bytes = 5 GB per day, ~2 TB per year

### 3. API and data
```
POST /urls  {longUrl}  -> {shortUrl}
GET  /{code}           -> 302 redirect

urls: code (PK) | long_url | created_at
```

### 4. Design
```
Client -> Load balancer -> Service -> Redis -> DB
                              +-> ID generator
```

### 5. Main question: how to create a short code?
| Way | Plus | Minus |
|---|---|---|
| Hash of the URL, first 7 characters | no shared counter | collisions, must be checked |
| **Unique number in base 62** | no collisions | needs an ID generator, codes are easy to guess |

7 characters in base 62 = 62^7 = **3.5 trillion** codes, more than enough.
Several servers: each one takes its own range of IDs (1-1000, 1001-2000), so they don't ask for every link.

### 6. Trade-offs
- **301 or 302?** 301 is cached by the browser: less load, but you can't count clicks. 302: every click
  goes through you.
- **Cache:** links almost never change, so cache-aside + LRU fits very well.
- **DB:** only access by key, so both PostgreSQL and a key-value DB are fine. Shard by `code` if needed.

Example: `UrlShortenerDemo` (base 62)
