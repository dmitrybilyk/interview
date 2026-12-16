# Scaling a database

Go step by step, from simple to complex:

1. **Indexes and better queries** - often enough (`_12_db/sql/indexes/indexes.md`)
2. **Connection pool** - reuse connections instead of opening a new one per request
3. **Cache** - fewer reads reach the DB (`_3_caching`)
4. **Read replicas** - for many **reads** (`replication`)
5. **Sharding** - for many **writes** or too much data (`sharding`)

| | Replication | Sharding |
|---|---|---|
| What | full copies of the same data | each DB has its own part of the data |
| Helps with | reads, and a server failure | writes and data size |
| Problem | a copy can be a bit behind | joins and transactions across shards are hard |

They are often used together: each shard has its own replicas.

**Interview answer:** "Sharding is my last step, because it makes everything harder. First indexes, a cache
and replicas."
