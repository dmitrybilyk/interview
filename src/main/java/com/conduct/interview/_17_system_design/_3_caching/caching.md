# Caching

Keep often used data in fast memory, so you don't ask the DB every time.

```
App -> Cache (hit: fast) -> DB (only on a miss)
```

**Good for:** data that is read often and changes rarely: products, profiles, settings.
**Bad for:** data that must always be fresh, such as an account balance before a payment.

**Trade-off:** faster reads and less DB load, but the data **can be old**. Always say how it gets updated.

- `strategies` - how data gets into the cache
- `eviction` - how data leaves the cache

### Common problems
- **Stale data** - the DB changed, the cache didn't. Fix: delete the value on update, and set a TTL.
- **Stampede** (also: *thundering herd*, *dog-pile*, *cache miss storm*) - many requests miss the cache at
  the same moment and all rush to the DB together. Two ways it happens:
  - **One popular key expires** -> 1000 requests for it miss at once. Fix: let one request load it while
    the others wait (single-flight / lock; Caffeine and `@Cacheable(sync = true)` do this), or refresh the
    key a bit before it expires.
  - **Many keys expire at the same second** -> e.g. after a deploy you warm up 100k keys at 10:00 with
    TTL = 1h, so at 11:00 they all expire together and the DB gets 100k queries at once. Fix: **random TTL
    (jitter)**: `ttl = 60 min + random(0..5 min)`. Now the keys expire one by one between 11:00 and 11:05,
    and the DB gets a steady trickle instead of one big wave.
    Like an office where everyone leaves at 18:00: a jam at the door. Let people leave between 18:00
    and 18:30, and nobody waits.
    Note: jitter does **not** help the single-hot-key case, because one key still expires at one moment.
- **Hot key** - one key gets most of the traffic (a viral post, a celebrity profile, a flash-sale product).
  Why it hurts: Redis Cluster stores each key on **one** node, so every request for that key goes to the
  same node. That node (its CPU and network) is overloaded while the others are idle. Adding nodes doesn't help.
  - **Fix: two-level cache.** Add a small in-memory cache (Caffeine) **inside each service instance**, in
    front of Redis: `L1 local (Caffeine) -> L2 Redis -> DB`. With 20 instances, the hot key is read from
    Redis about 20 times per TTL instead of 100k times a second; everything else is served from local memory.
  - **Catch:** each instance has its own copy, so after an update they can briefly disagree. Keep the
    local TTL short (a few seconds), or send an "evict key X" message over Redis Pub/Sub to every instance.
    Cache locally only small, hot, read-mostly data, because local memory is limited.
  - Other fixes: copy the key under N names (`post:42#1` .. `post:42#10`, read a random one) so the copies
    land on different nodes, or read from Redis replicas.

**Interview answer:** "I use cache-aside with Redis, delete the key on update and set a TTL as a safety net."

More about Redis: `_23_redis_cache/redis.md`
