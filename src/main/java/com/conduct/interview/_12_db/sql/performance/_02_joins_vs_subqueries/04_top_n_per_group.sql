-- 02 / 04: top-N per group: "the latest order of every customer"
-- DISTINCT ON vs ROW_NUMBER() vs LATERAL ... LIMIT 1
-- run: ./run.sh _02_joins_vs_subqueries/04_top_n_per_group.sql
\timing on
DROP INDEX IF EXISTS idx_orders_customer_created;

\echo '=== A. ROW_NUMBER() window: number the rows per customer, keep rn = 1. Sorts all 2M orders'
EXPLAIN (ANALYZE, BUFFERS)
SELECT count(*) FROM (
    SELECT o.*, row_number() OVER (PARTITION BY customer_id ORDER BY created_at DESC) AS rn
    FROM orders o) t
WHERE rn = 1;

\echo '=== B. DISTINCT ON (Postgres only): the first row per customer_id in the ORDER BY order. Also a big sort'
EXPLAIN (ANALYZE, BUFFERS)
SELECT count(*) FROM (
    SELECT DISTINCT ON (customer_id) *
    FROM orders
    ORDER BY customer_id, created_at DESC) t;

\echo '=== FIX: an index that matches "per customer, newest first"'
CREATE INDEX idx_orders_customer_created ON orders (customer_id, created_at DESC);
ANALYZE orders;

\echo '=== B again: DISTINCT ON can read the index in order: no sort'
EXPLAIN (ANALYZE, BUFFERS)
SELECT count(*) FROM (
    SELECT DISTINCT ON (customer_id) *
    FROM orders
    ORDER BY customer_id, created_at DESC) t;

\echo '=== C. LATERAL + LIMIT 1: for each customer, jump into the index and take 1 row'
\echo '    best when there are MANY orders per customer: it reads 1 entry per customer instead of all orders'
EXPLAIN (ANALYZE, BUFFERS)
SELECT count(*) FROM customers c
CROSS JOIN LATERAL (SELECT o.id, o.created_at FROM orders o
                    WHERE o.customer_id = c.id
                    ORDER BY o.created_at DESC
                    LIMIT 1) last;

\echo '=== top-3 per customer for a page of customers: LATERAL ... LIMIT 3'
EXPLAIN (ANALYZE, BUFFERS)
SELECT c.id, last.id, last.created_at FROM customers c
CROSS JOIN LATERAL (SELECT o.id, o.created_at FROM orders o
                    WHERE o.customer_id = c.id
                    ORDER BY o.created_at DESC LIMIT 3) last
WHERE c.id <= 20;

DROP INDEX idx_orders_customer_created;
