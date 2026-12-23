-- 01 / 02: composite index: the ORDER of columns matters
-- rule: equality (=) columns first, then the range / ORDER BY column
-- run: ./run.sh _01_indexes/02_composite_index_order.sql
\timing on
DROP INDEX IF EXISTS idx_orders_created_status, idx_orders_status_created;

\echo '=== query: new orders of the last 30 days'
\echo '=== BEFORE: no index'
EXPLAIN (ANALYZE, BUFFERS)
SELECT id, total FROM orders
WHERE status = 'new' AND created_at > now() - interval '30 days';

\echo '=== WRONG order: (created_at, status). Range column first -> it must walk all 30 days of entries'
CREATE INDEX idx_orders_created_status ON orders (created_at, status);
EXPLAIN (ANALYZE, BUFFERS)
SELECT id, total FROM orders
WHERE status = 'new' AND created_at > now() - interval '30 days';
DROP INDEX idx_orders_created_status;

\echo '=== RIGHT order: (status, created_at). Jump to status=new, then read only the needed date range'
CREATE INDEX idx_orders_status_created ON orders (status, created_at);
EXPLAIN (ANALYZE, BUFFERS)
SELECT id, total FROM orders
WHERE status = 'new' AND created_at > now() - interval '30 days';

\echo '=== leftmost prefix: (status, created_at) helps WHERE status = ... alone'
EXPLAIN (ANALYZE, BUFFERS)
SELECT count(*) FROM orders WHERE status = 'new';

\echo '=== but NOT WHERE created_at = ... alone (the first column is missing) -> no index use or a slow full index scan'
EXPLAIN (ANALYZE, BUFFERS)
SELECT count(*) FROM orders WHERE created_at > now() - interval '1 day';

\echo '=== ORDER BY ... LIMIT can be served by the index too: no Sort node, stops after 20 rows'
EXPLAIN (ANALYZE, BUFFERS)
SELECT id, created_at FROM orders
WHERE status = 'new'
ORDER BY created_at DESC
LIMIT 20;

DROP INDEX idx_orders_status_created;
