# 00. Measuring: never guess, look at the plan

| File | What |
|---|---|
| `01_explain_basics.sql` | `EXPLAIN` vs `EXPLAIN ANALYZE` vs `+ BUFFERS`; cold vs warm cache; safe EXPLAIN of an UPDATE |
| `02_join_types.sql` | Nested Loop, Hash Join, Merge Join: when the planner picks which |
| `03_pg_stat_statements.sql` | top queries of the whole DB, tables with many seq scans, unused indexes, cache hit ratio, sizes |
| `04_whats_running_now.sql` | active queries, who blocks whom, how to cancel |
| `05_reset_indexes.sql` | drop all lesson indexes, back to the start |

## The three commands
| | Runs the query? | Shows |
|---|---|---|
| `EXPLAIN q` | no | the plan + **estimates** |
| `EXPLAIN ANALYZE q` | **yes** | + real time and real row counts per node |
| `EXPLAIN (ANALYZE, BUFFERS) q` | yes | + pages read: `hit` (Postgres cache) / `read` (OS cache or disk) |

`EXPLAIN ANALYZE` of `UPDATE`/`DELETE` **really changes data**: wrap it in `BEGIN; ... ROLLBACK;`.

## What we saw here
- One customer's orders without an index: **Parallel Seq Scan, ~20 000 pages, 81-95 ms**. Lookup by primary
  key: **7 pages, 0.05 ms**.
- The second run of the Seq Scan still showed `read`, not `hit`. Scans of tables bigger than 1/4 of
  `shared_buffers` use a small ring buffer, so one big scan doesn't push everything else out of the cache.
  Those reads come from the OS page cache.
- Turning off hash joins (`SET enable_hashjoin = off`) made the planner sort 2M rows on disk for a merge join:
  **672 ms -> 976 ms**. The planner was right. `enable_*` settings are for experiments only.

## Rules
- Measure **warm** (run 2-3 times) and compare **pages**, not only milliseconds.
- Read the plan inside out: the deepest nodes run first. `actual time` = first row..last row, **per loop**.
  Multiply by `loops`.
- `rows=` (estimate) vs `actual rows=`: a big difference means the planner chose this plan for the wrong reasons.
- In production, start from `pg_stat_statements` sorted by **total** time (calls x mean). A 2 ms query
  called 1 million times matters more than a 5 s report run once a day.
