# 06. Statistics and VACUUM

| File | What | Measured |
|---|---|---|
| `01_stale_statistics.sql` | 300k rows inserted, statistics not updated -> the planner expects **1 row** | Nested Loop 1.7 s -> after `ANALYZE` Hash Join 0.5 s |
| `02_bloat_and_vacuum.sql` | 4 full-table UPDATEs leave 2M dead rows | 37 MB -> **183 MB**, 4 673 -> 23 364 pages per scan; VACUUM: space reusable, file stays 183 MB; VACUUM FULL: back to 37 MB |

## Statistics
The planner decides by **statistics**: row counts, most common values and their frequencies, histograms
(`pg_stats`). `ANALYZE` refreshes them; autovacuum runs it after ~10% of a table has changed.
- Symptom: `rows=1` estimated vs `actual rows=300000` -> a Nested Loop with 300 000 lookups instead of a hash join.
- **After a big batch load or migration, run `ANALYZE table` yourself** in the same job. Don't wait for autovacuum.
- Correlated columns (`city` + `country`): `CREATE STATISTICS ... ON city, country FROM t`.

## MVCC, dead tuples, VACUUM
An `UPDATE` in Postgres = insert a new row version + mark the old one dead. `DELETE` only marks rows dead.
Dead rows stay in the table until **VACUUM** makes their space reusable.
- `VACUUM`: no locks, space is reused, but the file **doesn't shrink**. Autovacuum does this automatically. Keep it ON.
- `VACUUM FULL`: rewrites the table, shrinks it, but takes an **exclusive lock** for the whole time.
  In production use `pg_repack`.
- Hot tables: let autovacuum run more often: `ALTER TABLE t SET (autovacuum_vacuum_scale_factor = 0.02)`.
- **A long or forgotten open transaction stops VACUUM from removing any dead rows newer than it, across the
  whole DB** (demo: `_07_locks_and_transactions/lock_demo.sh 4`).
- `UPDATE` of a column that is not indexed can be a **HOT** update (no index changes): one more reason not to
  index columns that change often.
