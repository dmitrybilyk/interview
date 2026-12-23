-- 04 / 02: the ORDER BY ... LIMIT trap: an index that matches ORDER BY but not WHERE
-- found by accident in the N+1 demo. Very common in real apps: "the latest N rows matching X"
-- run: ./run.sh _04_pagination/02_order_by_limit_trap.sql
\timing on
DROP INDEX IF EXISTS idx_orders_created_at, idx_orders_created_id;

\echo '=== "first 500 orders of the last 30 days, by id". The planner walks the PK index (already sorted by id)'
\echo '    and filters, hoping to find 500 matches soon. But recent orders are all at the END of the id order'
EXPLAIN (ANALYZE, BUFFERS)
SELECT id FROM orders
WHERE created_at > now() - interval '30 days'
ORDER BY id
LIMIT 500;
\echo '    look at "Rows Removed by Filter": ~1.9 million rows checked to return 500'

\echo '=== "FIX" 1: an index on the WHERE column... does NOT help. The planner still believes the PK walk is cheaper'
CREATE INDEX idx_orders_created_at ON orders (created_at);
ANALYZE orders;
EXPLAIN (ANALYZE, BUFFERS)
SELECT id FROM orders
WHERE created_at > now() - interval '30 days'
ORDER BY id
LIMIT 500;

\echo '=== FIX 2: does the business really need ORDER BY id? Order by the filter column -> 500 index entries, done'
EXPLAIN (ANALYZE, BUFFERS)
SELECT id FROM orders
WHERE created_at > now() - interval '30 days'
ORDER BY created_at, id
LIMIT 500;

\echo '=== FIX 3: keep ORDER BY id, but stop the planner from using the PK for sorting: ORDER BY id + 0'
\echo '    an expression is not "the id column", so the PK order is useless -> it filters by the created_at index, then sorts 55k rows'
EXPLAIN (ANALYZE, BUFFERS)
SELECT id FROM orders
WHERE created_at > now() - interval '30 days'
ORDER BY id + 0
LIMIT 500;
\echo '    (a hack, so leave a comment in the code why it is there. A MATERIALIZED CTE has the same effect)'

-- why it happens: the planner assumes matching rows are spread evenly across the index order.
-- When the filter column correlates with the sort column (time vs id), that assumption is wrong,
-- and statistics cannot tell it. Spot it in EXPLAIN: Index Scan on the PK + a huge "Rows Removed by Filter".
DROP INDEX idx_orders_created_at;
