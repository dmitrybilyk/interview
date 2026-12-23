-- 01 / 04: smarter indexes: covering (Index Only Scan), partial, BRIN
-- run: ./run.sh _01_indexes/04_covering_partial_brin.sql
\timing on
DROP INDEX IF EXISTS idx_orders_cust_incl, idx_orders_new_partial, idx_orders_status_full, idx_orders_created_brin, idx_orders_created_btree;

\echo '=== 1. COVERING index: all needed columns are in the index -> "Index Only Scan", the table is not touched'
\echo '    query: totals of one customer'
EXPLAIN (ANALYZE, BUFFERS)
SELECT customer_id, sum(total) FROM orders WHERE customer_id = 1000 GROUP BY customer_id;
CREATE INDEX idx_orders_cust_incl ON orders (customer_id) INCLUDE (total);
VACUUM orders;   -- Index Only Scan needs the visibility map, which VACUUM keeps up to date
EXPLAIN (ANALYZE, BUFFERS)
SELECT customer_id, sum(total) FROM orders WHERE customer_id = 1000 GROUP BY customer_id;
\echo '    look for "Heap Fetches: 0"'
DROP INDEX idx_orders_cust_incl;

\echo '=== 2. PARTIAL index: index only the rows you query. Status new is 2% of orders'
CREATE INDEX idx_orders_status_full  ON orders (created_at) ;
CREATE INDEX idx_orders_new_partial  ON orders (created_at) WHERE status = 'new';
SELECT indexrelname, pg_size_pretty(pg_relation_size(indexrelid)) AS size
FROM pg_stat_user_indexes WHERE indexrelname IN ('idx_orders_status_full', 'idx_orders_new_partial');
DROP INDEX idx_orders_status_full;
EXPLAIN (ANALYZE, BUFFERS)
SELECT id FROM orders WHERE status = 'new' ORDER BY created_at LIMIT 50;   -- a job queue: "take the oldest new orders"
\echo '    the WHERE of the query must match the WHERE of the index'
DROP INDEX idx_orders_new_partial;

\echo '=== 3. BRIN: a tiny index for huge tables whose rows are physically ordered (time series, logs)'
\echo '    it stores only min/max per block range. orders.created_at grows with insert order -> perfect'
CREATE INDEX idx_orders_created_btree ON orders (created_at);
CREATE INDEX idx_orders_created_brin  ON orders USING brin (created_at);
SELECT indexrelname, pg_size_pretty(pg_relation_size(indexrelid)) AS size
FROM pg_stat_user_indexes WHERE indexrelname IN ('idx_orders_created_btree', 'idx_orders_created_brin');
DROP INDEX idx_orders_created_btree;
EXPLAIN (ANALYZE, BUFFERS)
SELECT count(*) FROM orders WHERE created_at BETWEEN now() - interval '7 days' AND now();
DROP INDEX idx_orders_created_brin;
