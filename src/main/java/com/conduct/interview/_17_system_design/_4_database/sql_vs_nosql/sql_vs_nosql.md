# SQL vs NoSQL

| | SQL (PostgreSQL, MySQL) | NoSQL (MongoDB, Cassandra, DynamoDB) |
|---|---|---|
| Schema | fixed tables | flexible |
| Joins | yes | usually no, related data is stored together |
| Transactions | strong, across tables | often limited |
| Scaling writes | harder, manual sharding | often built in |
| Good for | orders, payments, related data | huge volume, simple queries by key |

### Which one?
| Need | Choice |
|---|---|
| Orders, payments, bookings | SQL |
| Cache, sessions, counters | Redis (key-value) |
| Documents with different fields | MongoDB (document) |
| Huge number of writes: messages, events | Cassandra (wide-column) |
| Text search | Elasticsearch, next to the main DB |

### Document DB (MongoDB): one JSON per thing
Each record is a JSON document. Related data is stored **inside** it, so one read gets everything, with no join:
```json
{ "_id": 1, "customer": "Anna", "status": "paid",
  "items": [ {"product": "book", "qty": 2}, {"product": "pen", "qty": 1} ] }
```
"Different fields": documents in one collection don't need the same structure. A phone has `screen` and
`battery`, a T-shirt has `size` and `color`. In SQL that's many nullable columns or an extra table; in
MongoDB each product simply has its own fields.
Good for product catalogs, user profiles, CMS content, anything read and written as a whole.

### Wide-column DB (Cassandra): a big sorted map, designed per query
Think of it as `Map<partitionKey, SortedMap<clusteringKey, row>>`:
```
partition key = chat_id       clustering key = time (sorted)
chat 42  ->  10:01 "hi"  |  10:02 "how are you"  |  10:05 "ok"  | ... millions more
chat 77  ->  09:00 "hello"  | ...
```
- **The partition key decides the server.** All messages of chat 42 are on the same node, stored sorted by time.
- "Give me the last 50 messages of chat 42" = go to one node, read one sorted slice. Very fast at any size.
- "Wide": one partition can hold millions of "columns" (rows), not a fixed set.
- The price: you can only query efficiently by the key. A different question ("all messages of user X")
  needs **another table** with that key, so the data is duplicated on purpose. No joins.
Good for chat messages, events, IoT sensor data, activity feeds: huge, append-mostly, read by key + time.

### Why NoSQL handles many writes better
1. **Many servers take writes, because sharding is built in.** Not all NoSQL DBs do it the same way:

   | Model | Who accepts a write for a key | Examples |
   |---|---|---|
   | **Leader per shard** | the primary of the key's shard; every shard has its own primary | MongoDB (sharded cluster), Redis Cluster, DynamoDB |
   | **Leaderless** | any node; it forwards the write to the replicas of that key | Cassandra, ScyllaDB |

   Either way there are **many** primaries in total (one per shard), so writes scale by adding shards.
   A single MongoDB replica set without sharding has one primary, just like PostgreSQL.
   In PostgreSQL **one primary** takes all writes and replicas help only reads (see `../database.md`).
   SQL can scale writes too, by sharding with Citus or Vitess, or with "distributed SQL" (CockroachDB,
   YugabyteDB, Google Spanner) that shards automatically, with a leader per range of keys.
2. **Cheap writes on disk (Cassandra: LSM tree).** A write is appended to a log and kept in memory, then
   flushed to disk later in big sequential chunks. No in-place update, no reading the old row first.
   PostgreSQL updates B-tree indexes in place (random disk I/O, every index), writes the WAL, checks
   constraints and foreign keys, and takes locks.
3. **Fewer guarantees = less work.** No joins, no foreign keys, no transactions across many rows, and often
   "eventually consistent" replicas. The DB does less per write.

This doesn't mean "SQL is slow". One PostgreSQL server handles thousands to tens of thousands of writes per
second, which is enough for most systems. NoSQL wins when you need **more than one machine can write**.
Its cost is that you design tables around the queries and give up joins and strong transactions.

**Interview answer:** "I start with PostgreSQL. I choose NoSQL when I have a concrete reason: very many
writes, or simple access by key at a huge scale."

More details: `_12_db/nosql/nosql.md`
