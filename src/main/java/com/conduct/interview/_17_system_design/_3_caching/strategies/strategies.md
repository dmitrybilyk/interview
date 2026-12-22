# Caching strategies

| Strategy | How it works | Plus | Minus |
|---|---|---|---|
| **Cache-aside** | the app checks the cache, on a miss reads the DB and fills the cache | simple, only used data is cached | the first read is slow |
| **Read-through** | the app talks **only to the cache**; on a miss the cache loads the value from the DB through a loader you gave it | simpler app code | the cache must support a loader |
| **Write-through** | write to the DB and the cache together | the cache is up to date | slower writes |
| **Write-behind** | write to the cache, save to the DB later | very fast writes | data is lost if the cache dies |

## Cache-aside vs read-through

The steps are the same: check the cache → on a miss read the DB → store the value → return it.
What changes is **who** does them.

**Cache-aside:** the app does every step itself. The cache is just a dumb key-value store.

```java
User get(long id) {
    User u = redis.get("user:" + id);          // 1. check the cache
    if (u == null) {
        u = userRepo.findById(id);             // 2. miss -> app reads the DB
        redis.set("user:" + id, u, ttl);       // 3. app fills the cache
    }
    return u;
}
```

**Read-through:** you give the cache a *loader* (a function "how to get a value by key") once, at setup.
After that the app only asks the cache. On a miss the cache calls the loader, stores the result and returns it.

```java
// setup, once
LoadingCache<Long, User> users = Caffeine.newBuilder()
        .expireAfterWrite(Duration.ofMinutes(10))
        .build(id -> userRepo.findById(id));   // the loader: the cache reads the DB

// app code: no DB call, no miss handling
User get(long id) {
    return users.get(id);
}
```

### Who can have a loader?

A loader is code that knows how to read **your** DB, so it always runs **in your app's process**.
The question is only which library calls it for you.

| | Loader? | How |
|---|---|---|
| **Caffeine** (in-memory, Java lib) | yes, built in | `Caffeine.newBuilder().build(id -> repo.findById(id))` gives a `LoadingCache` |
| **Spring Cache** (`@Cacheable`) | yes: the method body is the loader | works on top of any backend: ConcurrentMap, Caffeine, Redis |
| **Redis server** | **no** | it's a separate server, it can't call your DB or your Java code |
| **Redis + a client lib** | yes, in the client | Spring `@Cacheable` with `RedisCacheManager`, or Redisson `MapLoader` |

So "Redis as a read-through cache" really means: Redis stores the data, and a library in your app
(Spring or Redisson) runs the miss logic so your code doesn't have to.

**Spring `@Cacheable`** (runnable: `SpringCacheableDemo`):

```java
@Cacheable("users")                 // proxy checks cache "users", key = id
public User getUser(long id) {
    return userRepo.findById(id);   // runs only on a miss = the loader
}

@CacheEvict(value = "users", key = "#id")
public void updateUser(long id, User u) { userRepo.save(u); }
```

Switch the backend by changing one bean, the service code stays the same:

```java
@Bean CacheManager cacheManager() { return new ConcurrentMapCacheManager("users"); }  // HashMap
@Bean CacheManager cacheManager() {                                                     // Caffeine
    var m = new CaffeineCacheManager("users");
    m.setCaffeine(Caffeine.newBuilder().expireAfterWrite(Duration.ofMinutes(10)).maximumSize(10_000));
    return m;
}
@Bean CacheManager cacheManager(RedisConnectionFactory cf) {                            // Redis
    return RedisCacheManager.builder(cf)
            .cacheDefaults(RedisCacheConfiguration.defaultCacheConfig().entryTtl(Duration.ofMinutes(10)))
            .build();
}
```

**Caffeine directly** (needs `com.github.ben-manes.caffeine:caffeine`):

```java
LoadingCache<Long, User> users = Caffeine.newBuilder()
        .maximumSize(10_000)
        .expireAfterWrite(Duration.ofMinutes(10))
        .build(id -> userRepo.findById(id));   // CacheLoader

users.get(42L);          // miss -> loader runs, value stored; next call -> hit
users.invalidate(42L);   // on update
```

**Redisson** (Redis client with a loader):

```java
MapOptions<Long, User> opts = MapOptions.<Long, User>defaults()
        .loader(new MapLoader<>() {
            public User load(Long id) { return userRepo.findById(id); }  // runs in your app
            public Iterable<Long> loadAllKeys() { return List.of(); }
        });
RMap<Long, User> users = redisson.getMap("users", opts);

users.get(42L);   // not in Redis -> Redisson calls load(), writes the value to Redis, returns it
```

**No library** (runnable: `ReadThroughDemo`): a map plus a function, `store.computeIfAbsent(key, loader)`.
That's the whole idea.

Why it matters:
- **Less code:** the miss logic lives in one place, not in every service that reads users.
- **Stampede protection:** if 100 requests miss the same key at once, a loading cache like Caffeine
  runs the loader **once** and the others wait. In naive cache-aside all 100 hit the DB.
- **Catch:** the cache must know how to load. Plain Redis can't call your DB, so with Redis you either
  write cache-aside or wrap it (Spring `@Cacheable`, Redisson `MapLoader`) to make it look like read-through.

**Default choice: cache-aside.** On update, write to the DB and **delete** the key. Why not update it? Two
parallel updates could leave the older value in the cache.

Examples: `CacheAsideDemo`, `ReadThroughDemo`, `SpringCacheableDemo`, `WriteThroughDemo`
