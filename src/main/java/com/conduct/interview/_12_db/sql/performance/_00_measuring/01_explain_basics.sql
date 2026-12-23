-- 00 / 01: how to measure a query
-- run: ./run.sh _00_measuring/01_explain_basics.sql
\timing on
\echo '=== 1. EXPLAIN: the PLAN only, the query is NOT executed. Numbers are estimates'
EXPLAIN
SELECT * FROM orders WHERE customer_id = 42;

\echo '=== 2. EXPLAIN ANALYZE: runs the query, shows real time and real rows'
\echo '    compare "rows=" (estimate) with "actual ... rows=" (reality): a big difference = bad statistics'
EXPLAIN ANALYZE
SELECT * FROM orders WHERE customer_id = 42;

\echo '=== 3. + BUFFERS: how many 8 KB pages were read. shared hit = from cache (RAM), read = from disk'
\echo '    pages are the best measure: time depends on the cache and the machine, pages do not'
EXPLAIN (ANALYZE, BUFFERS)
SELECT * FROM orders WHERE customer_id = 42;

\echo '=== 4. Run it again. Surprise: still mostly "read". A Seq Scan of a table bigger than 1/4 of shared_buffers'
\echo '    uses a small ring buffer so one big scan does not push everything else out of the cache.'
\echo '    "read" here comes from the OS page cache (fast), not from disk. Index scans DO stay in shared_buffers.'
\echo '    Rule: run a query 2-3 times and compare warm runs; compare PAGES (hit + read) more than milliseconds'
EXPLAIN (ANALYZE, BUFFERS)
SELECT * FROM orders WHERE customer_id = 42;

\echo '=== 5. An index lookup by primary key: compare the pages and the time with the Seq Scan above'
EXPLAIN (ANALYZE, BUFFERS)
SELECT * FROM orders WHERE id = 42;

\echo '=== 6. EXPLAIN ANALYZE of UPDATE/DELETE really changes data. Wrap it in a transaction and roll back:'
BEGIN;
EXPLAIN ANALYZE UPDATE orders SET comment = 'x' WHERE id = 1;
ROLLBACK;
