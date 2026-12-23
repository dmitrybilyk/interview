# 05. Aggregation, sorting and memory

| File | What | Measured |
|---|---|---|
| `01_work_mem_spill.sql` | a sort that doesn't fit into `work_mem` goes to disk | 2M rows: `external merge Disk: 64 MB` 2.98 s -> `quicksort` in memory 2.21 s; `ORDER BY ... LIMIT 10` (top-N heapsort, 26 kB) 0.78 s |
| `02_counting.sql` | exact `count(*)` vs estimates; `EXISTS` vs `count(*) > 0` | count of 6M: 341 ms vs `reltuples`: instant; estimate 57 400 vs exact 59 931; `EXISTS` 0.13 ms vs `count > 0` 125 ms |
| `03_materialized_view.sql` | precompute a heavy dashboard query | **13.2 s -> 0.11 ms**; refresh takes ~11 s |

## work_mem
- It's memory **per sort / hash operation**, per connection. When a sort doesn't fit, it spills to temp files:
  `Sort Method: external merge Disk: ...`; for hashes, `Batches: 16` instead of 1, or `Disk Usage`.
- More memory helped ~25% here, not 10x: Postgres spills efficiently. **Doing less work beats more memory:**
  sorting only the top 10 needed 26 kB.
- Don't raise it globally: 100 connections x 3 sorts x 256 MB = 75 GB. Raise it for one heavy query
  (`SET LOCAL work_mem = '256MB'` inside its transaction), or for a reporting role.
- Find spills: `log_temp_files = 0`, or `temp_blks_written` in `pg_stat_statements`.

## Counting
- `count(*)` reads every row (MVCC: Postgres must check each row's visibility). There is no stored row count.
- Need "about N"? Use `pg_class.reltuples`, or the planner's estimate for a WHERE (`count_estimate()` in the file).
- Need "any?" -> `EXISTS` / `LIMIT 1`. In Spring Data: `existsBy...` instead of `countBy... > 0`.

## Materialized views
A view whose result is **stored**. Reading it is instant; `REFRESH MATERIALIZED VIEW CONCURRENTLY` (needs a
unique index) recomputes it without blocking readers. The data is as old as the last refresh: fine for
dashboards and reports, wrong for balances and stock levels. The next steps up are summary tables maintained
by the app, or a separate analytics DB.
