# 01. Indexes

| File | What | Measured |
|---|---|---|
| `01_missing_index.sql` | an unindexed FK column: slow lookups **and** slow deletes of the parent | lookup 92 ms -> 0.36 ms; `DELETE` customer 237 ms -> 0.2 ms |
| `02_composite_index_order.sql` | `(status, created_at)` vs `(created_at, status)`; leftmost prefix; ORDER BY + LIMIT from the index | 109 ms (none) / 7.6 ms (wrong order) / 1.1 ms (right order); top-20 page 0.13 ms |
| `03_index_not_used.sql` | function on the column, `date(col)`, leading `%`, low selectivity, type mismatch | `lower(email)` 80 ms -> 0.05 ms with an expression index; `date(created_at)=` 186 ms vs range 0.8 ms |
| `04_covering_partial_brin.sql` | `INCLUDE` (Index Only Scan), partial index, BRIN | partial index 888 kB vs 43 MB; BRIN 24 kB vs B-tree 43 MB |
| `05_index_cost_on_writes.sql` | insert 500k rows with 0 vs 5 indexes | 2.1 s -> 9.3 s |

## Key rules
1. **Index your foreign keys.** Postgres doesn't do it automatically. Without one, every `JOIN`, every
   "children of X" lookup and every `DELETE` of a parent (the FK check) scans the whole child table.
   `01_missing_index.sql` ends with a query that lists all FKs without an index.
2. **Composite index: equality columns first, then the range / sort column.** `WHERE status = ? AND created_at > ?`
   -> `(status, created_at)`. The index is used for its **leftmost** columns only: `(a, b)` helps `WHERE a`, not `WHERE b`.
3. **Leave the column alone in WHERE** ("sargable"):

   | Index NOT used | Index used |
   |---|---|
   | `lower(email) = ?` | an index on `lower(email)`, or store it lower-cased |
   | `date(created_at) = ?` | `created_at >= ? AND created_at < ? + 1 day` |
   | `extract(year from d) = 2025` | `d >= '2025-01-01' AND d < '2026-01-01'` |
   | `amount * 1.2 > 100` | `amount > 100 / 1.2` |
   | `bigint_col = 42.0` (numeric param) | the same type as the column (`Long` in Java) |
   | `LIKE '%abc%'` | `LIKE 'abc%'` (+ `text_pattern_ops`), or `pg_trgm` + GIN for "contains" |

4. **Low selectivity is a valid reason to skip the index.** `status = 'active'` (90% of rows) -> Seq Scan
   is cheaper (62 ms). `status = 'banned'` (1%) -> Index Scan (1.6 ms). Indexes help when they filter out most rows.
5. **Covering index** (`INCLUDE (col)`): the query is answered from the index alone (`Index Only Scan`,
   `Heap Fetches: 0`). It needs a recently vacuumed table.
6. **Partial index** (`WHERE status = 'new'`): tiny and fast for "hot" subsets: queues, active records, soft delete
   (`WHERE deleted_at IS NULL`). The query's WHERE must match the index's WHERE.
7. **BRIN** for huge append-only tables ordered by time (logs, events): ~1000x smaller than a B-tree.
8. **Every index costs on writes** (here, 5 indexes made inserts 4.5x slower) and on disk. Remove unused
   ones (`_00_measuring/03_pg_stat_statements.sql` lists them).
9. **Production:** `CREATE INDEX CONCURRENTLY`. A plain `CREATE INDEX` blocks writes to the table while it builds.

Lessons later on recreate the indexes they need (`IF NOT EXISTS`). `idx_orders_customer_id` is left on purpose.
