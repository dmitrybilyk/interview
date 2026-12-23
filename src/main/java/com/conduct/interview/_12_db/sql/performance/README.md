# Postgres performance lab

A local Postgres with a realistic shop database (**8 million rows**) and runnable lessons. Each lesson
shows a problem, measures it, fixes it and measures again. All numbers in the READMEs were measured on
this lab (a laptop, Postgres 17). Yours will differ, but the **ratios** should be similar.

## Start
```bash
cd src/main/java/com/conduct/interview/_12_db/sql/performance
docker compose up -d                 # first start generates the data: ~1 minute
docker compose logs -f db            # wait for "database system is ready to accept connections"
./run.sh _01_indexes/01_missing_index.sql
```
- **psql:** `docker compose exec db psql -U perf -d shop`
- **IntelliJ / DBeaver:** `jdbc:postgresql://localhost:5433/shop`, user `perf`, password `perf`
  (port 5433, so it doesn't clash with your other Postgres on 5432)
- **Java demos** (`NPlusOneDemo`, `BatchInsertDemo`): run `main()` from the IDE
- **Start over:** `./run.sh _00_measuring/05_reset_indexes.sql` (drops the lesson indexes), or regenerate
  everything: `docker compose down -v && docker compose up -d`
- **Stop:** `docker compose stop` (keeps the data) / `docker compose down -v` (deletes it)

## The data
| Table | Rows | Notes |
|---|---|---|
| `customers` | 200 000 | `country` and `status` are skewed (90% active); ~10% never ordered |
| `products` | 10 000 | |
| `orders` | 2 000 000 | `created_at` grows with `id` (3 years); ~1% have `customer_id = NULL` (guest checkout) |
| `order_items` | 6 000 000 | 1-5 per order |

**On purpose, the only indexes are the primary keys and `customers.email`.** Postgres does not create
indexes on foreign keys by itself, and that is lesson 1. Sizes and counts are at the top of `init/02_data.sql`.

## Lessons (in this order)
| Folder | What you learn | The headline result |
|---|---|---|
| [`_00_measuring`](_00_measuring/README.md) | `EXPLAIN (ANALYZE, BUFFERS)`, join algorithms, `pg_stat_statements`, what is running now | how to read a plan |
| [`_01_indexes`](_01_indexes/README.md) | missing FK index, column order, why an index is ignored, covering / partial / BRIN, write cost | 92 ms -> 0.4 ms |
| [`_02_joins_vs_subqueries`](_02_joins_vs_subqueries/README.md) | IN vs EXISTS vs JOIN, the NOT IN trap, correlated subquery vs GROUP BY vs LATERAL, top-N per group, CTEs | NOT IN: **wrong result** and 10 s+ vs 0.27 s |
| [`_03_n_plus_1`](_03_n_plus_1/README.md) | N+1 from Java (JDBC), and the fixes JPA uses | 501 queries 852 ms -> 1 query 6 ms |
| [`_04_pagination`](_04_pagination/README.md) | OFFSET vs keyset, the ORDER BY + LIMIT trap | page 50 000: 342 ms -> 0.15 ms |
| [`_05_aggregation_and_memory`](_05_aggregation_and_memory/README.md) | `work_mem` and disk sorts, fast counts, materialized views | dashboard 13 s -> 0.1 ms |
| [`_06_statistics_and_vacuum`](_06_statistics_and_vacuum/README.md) | stale statistics -> bad plans, MVCC bloat, VACUUM | 5x bigger table after updates |
| [`_07_locks_and_transactions`](_07_locks_and_transactions/README.md) | lock waits, the migration that blocks everything, SKIP LOCKED queues, idle transactions, deadlocks | one ALTER TABLE blocks all reads |
| [`_08_batch_writes`](_08_batch_writes/README.md) | commit per row vs batch vs `reWriteBatchedInserts` vs COPY, upsert, batched updates | 249 -> 116 000 rows/s |

## "This query is slow": the checklist
1. **Get the real plan:** `EXPLAIN (ANALYZE, BUFFERS) <query>` with real parameter values. Run it 2-3 times, use a warm run.
2. **Find the node where the time goes:** the `actual time` of a node includes its children. Look for the
   biggest jump.
3. **Compare `rows=` (estimate) with `actual rows=`.** 10x or more off = a statistics problem -> `ANALYZE` (lesson 06).
4. **A `Seq Scan` with `Rows Removed by Filter` much bigger than the rows returned** -> a missing or unusable
   index (lesson 01). Check for a function on the column, a type mismatch, a leading `%`.
5. **`Nested Loop` with `loops=` in the hundreds of thousands** -> often a bad estimate; a hash join would be better.
6. **`Sort Method: external merge Disk`** or `Batches: > 1` -> not enough `work_mem`, or sorting too much (lesson 05).
7. **The plan is fast but the app is slow** -> count the queries (N+1, lesson 03), check pool waits and locks (lesson 07).
8. **Fix one thing, measure again.** Compare pages (`Buffers`) as well as milliseconds.

## Reading a plan in 30 seconds
```
Hash Join  (cost=5022..35622 rows=833333 width=3) (actual time=53.7..456.2 rows=659966 loops=3)
            ^ planner estimate, arbitrary units      ^ real ms: first row..all rows   ^ executed 3 times (per-loop numbers!)
  Buffers: shared hit=961 read=19119      <- 8 KB pages: hit = from Postgres cache, read = from OS cache or disk
```
| Node | Means | OK when |
|---|---|---|
| `Seq Scan` | read the whole table | small table, or most rows are needed |
| `Index Scan` | walk the index, fetch each row from the table | few rows |
| `Index Only Scan` | everything comes from the index, `Heap Fetches: 0` is ideal | always good |
| `Bitmap Index/Heap Scan` | collect matching pages from the index, then read them in order | a medium number of rows |
| `Nested Loop` | for each outer row, look up the inner side | the outer side is small |
| `Hash Join` | hash the smaller side, scan the bigger one | big inputs |
| `Merge Join` | zip two sorted inputs | both are already sorted |

## For Java / Spring developers
- **Log slow queries and their count** in tests: Hibernate `generate_statistics`, or a datasource proxy
  (p6spy / datasource-proxy). An N+1 is visible as hundreds of identical statements.
- **Timeouts:** set `statement_timeout` (per role or `?options=-c statement_timeout=5s` in the JDBC URL) and
  `idle_in_transaction_session_timeout`. A runaway query should fail, not hang the pool.
- **Connection pool:** more connections are *not* faster. HikariCP's guide: start around
  `(CPU cores x 2) + disks` on the DB side, shared by all app instances. 10 instances x 50 connections =
  500 Postgres processes fighting for 8 cores.
- **Parameter types:** a `String`/`BigDecimal` parameter compared with a `bigint` column can turn off the index (lesson 01/03).
- **`@Transactional` scope:** no HTTP calls inside a transaction; locks and snapshots are held the whole time (lesson 07).
- **Migrations on big tables:** `CREATE INDEX CONCURRENTLY`, a `lock_timeout`, batched backfills (lessons 07, 08).

Theory notes in the parent folder: [`../indexes/indexes.md`](../indexes/indexes.md), [`../sql.md`](../sql.md).
