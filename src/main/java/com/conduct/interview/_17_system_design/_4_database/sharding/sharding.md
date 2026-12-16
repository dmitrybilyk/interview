# Sharding

Split the data between several DBs. Each one (a shard) holds only its own part of the rows.

```
user 1, 4, 7 -> shard 1      user 2, 5, 8 -> shard 2      user 3, 6, 9 -> shard 0
```

### How to choose the shard
| Way | Plus | Minus |
|---|---|---|
| Range (A-M, N-Z) | easy range queries | one shard can get most of the load |
| `hash(key) % N` | even load | a new shard moves most of the data |
| Consistent hashing | a new shard moves only its own part | more complex |

Adding a 4th shard to 3 in the demos: `% N` moves **75%** of users, consistent hashing about **25%**.

### Shard key
The most important decision. A good key spreads the load evenly and is in most queries, e.g. `user_id`:
all the data of one user is in one place. A bad key is `country`: one huge shard and many tiny ones.

### What you pay
- joins and transactions between shards are hard (see `_13_event_driven/_03_saga.md`)
- a query without the shard key must ask all shards
- auto-increment IDs are not unique across shards, so you need UUIDs or an ID generator

Examples: `ModuloShardingDemo`, `ConsistentHashingDemo`
