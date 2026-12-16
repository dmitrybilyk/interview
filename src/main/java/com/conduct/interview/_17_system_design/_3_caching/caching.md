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
- **Stampede** - a popular key expires and 1000 requests hit the DB at once. Fix: let one request load it
  while the others wait, or add a random part to the TTL.
- **Hot key** - one key gets most of the traffic. Fix: a small local cache in each server.

**Interview answer:** "I use cache-aside with Redis, delete the key on update and set a TTL as a safety net."

More about Redis: `_23_redis_cache/redis.md`
