# Cache eviction

Memory is limited and data gets old, so something has to be removed.

| Policy | Removes | Solves |
|---|---|---|
| **LRU** | what was not used for the longest time | no space (the most common choice) |
| **LFU** | what is used least often | no space, when the popular items rarely change |
| **TTL** | what is older than N seconds | old data |

LRU and TTL are usually used **together**: LRU limits the size, TTL limits the age.

**How to choose a TTL?** Ask how old the data may be: prices - seconds, a list of countries - a day.

Examples: `LruCacheDemo` (an LRU cache in a few lines with `LinkedHashMap`, a popular coding task), `TtlCacheDemo`
