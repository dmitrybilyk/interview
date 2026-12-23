# 08. Batch writes

Run `BatchInsertDemo.main()` (needs `docker compose up -d`) and `./run.sh _08_batch_writes/01_copy_vs_insert.sql`.

| From Java (JDBC) | Measured |
|---|---|
| one INSERT per row, **autocommit** | **249 rows/s** (every commit waits for a disk flush) |
| one INSERT per row, one transaction | 7 724 rows/s |
| `addBatch()` / `executeBatch()` every 1000 rows | 47 058 rows/s |
| batch + **`reWriteBatchedInserts=true`** (JDBC URL) | **116 279 rows/s** |
| `COPY` 1M rows from CSV (SQL file) | ~420 000 rows/s (2.4 s) |

## Rules
- **Commit in batches**, not per row: a commit is an fsync of the WAL. That alone is ~30x here.
- **JDBC batching** cuts round trips. `reWriteBatchedInserts=true` makes the Postgres driver send multi-row
  `INSERT ... VALUES (...), (...)`, a further 2.5x.
- **Hibernate:** `spring.jpa.properties.hibernate.jdbc.batch_size=1000`, `order_inserts=true`,
  `order_updates=true`. Batching is silently **disabled for `GenerationType.IDENTITY`** ids: use a `SEQUENCE`
  with `allocationSize` (e.g. 50).
- **Huge loads:** `COPY` (from Java: `org.postgresql.copy.CopyManager`). For a one-time load into a new table,
  create the indexes after the load (`_01_indexes/05_index_cost_on_writes.sql`: 5 indexes = 4.5x slower inserts).
- **Upsert** in one statement: `INSERT ... ON CONFLICT (id) DO UPDATE SET ...`, not a SELECT followed by
  INSERT or UPDATE (which also has a race condition).
- **Mass UPDATE/DELETE in batches** (`WHERE id IN (SELECT id ... LIMIT 50000)` in a loop, committing each
  batch): short locks, and autovacuum keeps up.
