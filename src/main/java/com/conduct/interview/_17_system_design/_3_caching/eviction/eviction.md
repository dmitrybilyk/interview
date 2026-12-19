# Cache eviction

Memory is limited and data gets old, so something has to be removed.

| Policy | Removes | Solves |
|---|---|---|
| **LRU** (Least Recently Used) | what was not used for the longest time | no space (the most common choice) |
| **LFU** (Least Frequently Used) | what is used least often | no space, when the popular items rarely change |
| **TTL** (Time To Live) | what is older than N seconds | old data |

### LRU - Least Recently Used
Looks at **when** an item was last used. The one nobody touched for the longest time goes first.

Like the apps on your phone: when memory is full, the app you haven't opened for the longest time is closed.

```
Cache for 3 items: [A, B, C]    order of use: A (oldest) ... C (newest)
read A      -> [B, C, A]        A is now the newest
add D       -> [C, A, D]        no space: B was used longest ago, so B goes
```

- **Plus:** simple, works well in most cases
- **Minus:** one big scan (e.g. a report that reads everything once) pushes out the really popular items

### LFU - Least Frequently Used
Looks at **how many times** an item was used. The one with the fewest reads goes first.

Like a bookshelf: you keep the books you open often, and give away the ones you opened once.

```
Reads so far: A = 50, B = 2, C = 30
add D       -> no space: B was read only 2 times, so B goes
```

- **Plus:** popular items stay, even if nobody read them in the last minute
- **Minus:** an item that was popular yesterday has a high count and can stay for a long time, even if
  nobody needs it today. And a new item starts at 0, so it's the first to go

### TTL - Time To Live
Each item gets an expiry time. When the time is up, it's removed, however popular it is.

Like milk with a "best before" date: after the date you throw it away, even if you liked it.

```
put price = 100, TTL 60 s
after 30 s  -> 100
after 61 s  -> gone, load the fresh price from the DB
```

- **Plus:** data is never older than the TTL
- **Minus:** it doesn't care about space. And until the time is up, the data can be old

**How to choose a TTL?** Ask how old the data may be: prices - seconds, a list of countries - a day.

### Which one?
- **LRU** - the default choice
- **LFU** - the same items stay popular for a long time, e.g. the top products of a shop
- **TTL** - almost always, **together** with LRU or LFU: one limits the size, TTL limits the age

Examples:
- `LruCacheDemo` - an LRU cache in a few lines with `LinkedHashMap`, a popular coding task
- `LfuCacheDemo` - a simple LFU cache: keeps the popular item that LRU would remove
- `TtlCacheDemo`
