# Caching strategies

| Strategy | How it works | Plus | Minus |
|---|---|---|---|
| **Cache-aside** | the app checks the cache, on a miss reads the DB and fills the cache | simple, only used data is cached | the first read is slow |
| **Read-through** | same, but the cache itself reads the DB | simpler app code | the cache must support it |
| **Write-through** | write to the DB and the cache together | the cache is up to date | slower writes |
| **Write-behind** | write to the cache, save to the DB later | very fast writes | data is lost if the cache dies |

**Default choice: cache-aside.** On update, write to the DB and **delete** the key. Why not update it? Two
parallel updates could leave the older value in the cache.

Examples: `CacheAsideDemo`, `WriteThroughDemo`
