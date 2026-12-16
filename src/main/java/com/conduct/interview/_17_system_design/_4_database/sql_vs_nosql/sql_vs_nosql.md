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

**Interview answer:** "I start with PostgreSQL. I choose NoSQL when I have a concrete reason: very many
writes, or simple access by key at a huge scale."

More details: `_12_db/nosql/nosql.md`
