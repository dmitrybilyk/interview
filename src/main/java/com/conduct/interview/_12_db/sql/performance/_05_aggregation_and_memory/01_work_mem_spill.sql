-- 05 / 01: work_mem: memory for EACH sort / hash in a query. Too small -> spills to disk files
-- run: ./run.sh _05_aggregation_and_memory/01_work_mem_spill.sql
\timing on
SET max_parallel_workers_per_gather = 0;   -- one process, so the numbers are easy to read

\echo '=== work_mem = 4MB (the default): sorting 2M rows does not fit -> "Sort Method: external merge  Disk: ..."'
SHOW work_mem;
EXPLAIN (ANALYZE, BUFFERS)
SELECT id, customer_id, total FROM orders ORDER BY total DESC OFFSET 1999990;

\echo '=== work_mem = 256MB for this session only: the sort fits -> "quicksort  Memory: ..."'
SET work_mem = '256MB';
EXPLAIN (ANALYZE, BUFFERS)
SELECT id, customer_id, total FROM orders ORDER BY total DESC OFFSET 1999990;
RESET work_mem;

\echo '=== hashes spill too: Hash Join shows "Batches: 16" (instead of 1), HashAggregate shows "Disk Usage"'
\echo '    (03_materialized_view.sql shows a "Batches: 16" hash join). More memory is not always faster though:'
\echo '    measure. Here the sort got ~25% faster, not 10x: Postgres spills to disk efficiently'

\echo '=== an even better fix: do not sort at all. ORDER BY ... LIMIT reads only the top rows'
\echo '    (no index on total: it uses a "top-N heapsort" that keeps only 10 rows in memory)'
EXPLAIN (ANALYZE, BUFFERS)
SELECT id, customer_id, total FROM orders ORDER BY total DESC LIMIT 10;

RESET max_parallel_workers_per_gather;
-- careful: work_mem is per operation, per connection. 100 connections x 3 sorts x 256MB = 75 GB.
-- raise it for ONE session / ONE heavy report:  SET LOCAL work_mem = '256MB' inside its transaction,
-- or for a role:  ALTER ROLE reporting SET work_mem = '256MB';
-- find spills in production: log_temp_files = 0 (logs every temp file), or temp_blks_written in pg_stat_statements
