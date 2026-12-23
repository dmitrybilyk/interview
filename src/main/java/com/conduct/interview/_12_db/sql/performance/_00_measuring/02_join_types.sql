-- 00 / 02: the three join algorithms. The planner picks one by the estimated row counts.
-- run: ./run.sh _00_measuring/02_join_types.sql
\timing on

\echo '=== Nested Loop: for each row on the left, look up rows on the right (needs an index there).'
\echo '    Best when the left side is SMALL.'
EXPLAIN (ANALYZE, BUFFERS)
SELECT o.id, c.name
FROM orders o
JOIN customers c ON c.id = o.customer_id
WHERE o.id BETWEEN 1 AND 10;

\echo '=== Hash Join: build a hash table from the smaller side, then scan the bigger side once.'
\echo '    Best for BIG unsorted inputs. Watch "Batches: N" > 1 = the hash did not fit into work_mem'
EXPLAIN (ANALYZE, BUFFERS)
SELECT c.country, count(*)
FROM orders o
JOIN customers c ON c.id = o.customer_id
GROUP BY c.country;

\echo '=== Merge Join: both sides sorted by the join key (e.g. both read by their PK index), then zipped.'
EXPLAIN (ANALYZE, BUFFERS)
SELECT o.id, o2.id
FROM orders o
JOIN orders o2 ON o2.id = o.id
WHERE o.id < 200000 AND o2.id < 200000;   -- both sides read in id order by the PK index

\echo '=== For experiments only: switch a join type off and see what the planner does instead (and how much slower)'
SET enable_hashjoin = off;
EXPLAIN (ANALYZE)
SELECT c.country, count(*)
FROM orders o
JOIN customers c ON c.id = o.customer_id
GROUP BY c.country;
RESET enable_hashjoin;
-- never set enable_* in production: fix the reason (statistics, an index, the query) instead
