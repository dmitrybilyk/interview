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

**Why replication helps reads and failures, but not writes:**
- Every replica has **all** the data, so any of them can answer a read. 1 primary + 3 replicas = about 4x more reads.
- If the primary dies, a replica already has the data and is promoted to primary.
- But every write must happen on **every** copy: the primary writes it, then each replica writes it too.
  Adding replicas adds no write capacity. And each copy still stores **100%** of the data, so it doesn't
  help when the data no longer fits on one server.

**Why sharding helps writes and size, but not failures:**
- Each shard holds only **its part** of the data (e.g. users A-M on shard 1, N-Z on shard 2), so a write goes
  to **one** shard only. 4 shards = about 4x more writes, and each server stores 1/4 of the data.
  One write is **not** much faster. The gain is that 4 servers write **in parallel**, each with its own
  CPU and disk, like 4 cashiers instead of 1: each customer is served just as fast, but the queue moves 4x faster.
  (Bonus: a smaller shard keeps more of its indexes in RAM, so each write gets a bit faster too.)
- But each piece of data lives in **one** place: if a shard dies, its part is gone. That's why each shard
  gets its own replicas.

They are often used together: each shard has its own replicas.

**Interview answer:** "Sharding is my last step, because it makes everything harder. First indexes, a cache
and replicas."
