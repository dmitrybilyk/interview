-- 02 / 03: a correlated subquery in SELECT vs JOIN + GROUP BY vs LATERAL
-- "list customers with their number of orders and their last order date"
-- the answer to "which is faster" depends on HOW MANY rows you return
-- run: ./run.sh _02_joins_vs_subqueries/03_correlated_subquery.sql
\timing on
CREATE INDEX IF NOT EXISTS idx_orders_customer_id ON orders (customer_id);

\echo '############ CASE 1: ONE PAGE of 20 customers (typical for an API): Polish customers, newest first, page 51'

\echo '=== A. correlated subqueries: run only for the 20 returned rows -> 20 x 2 small index lookups. FAST'
EXPLAIN (ANALYZE, BUFFERS)
SELECT c.id, c.name,
       (SELECT count(*)          FROM orders o WHERE o.customer_id = c.id) AS orders,
       (SELECT max(o.created_at) FROM orders o WHERE o.customer_id = c.id) AS last_order
FROM customers c
WHERE c.country = 'PL'
ORDER BY c.created_at DESC
LIMIT 20 OFFSET 1000;

\echo '=== B. JOIN + GROUP BY: joins and groups the orders of ALL Polish customers, then keeps 20. ~10x slower'
EXPLAIN (ANALYZE, BUFFERS)
SELECT c.id, c.name, count(o.id) AS orders, max(o.created_at) AS last_order
FROM customers c
LEFT JOIN orders o ON o.customer_id = c.id
WHERE c.country = 'PL'
GROUP BY c.id
ORDER BY c.created_at DESC
LIMIT 20 OFFSET 1000;

\echo '=== C. LATERAL: "for each row on the left, run this subquery". Like A, but one subquery for several columns'
EXPLAIN (ANALYZE, BUFFERS)
SELECT c.id, c.name, s.orders, s.last_order
FROM customers c
CROSS JOIN LATERAL (SELECT count(*) AS orders, max(o.created_at) AS last_order
                    FROM orders o WHERE o.customer_id = c.id) s
WHERE c.country = 'PL'
ORDER BY c.created_at DESC
LIMIT 20 OFFSET 1000;

\echo '=== note: ORDER BY c.id makes B fast too: it walks both indexes in customer id order and stops after 20 groups.'
\echo '    The planner is smart sometimes, so always check the plan instead of trusting a rule.'
EXPLAIN (ANALYZE)
SELECT c.id, count(o.id) FROM customers c
LEFT JOIN orders o ON o.customer_id = c.id
GROUP BY c.id ORDER BY c.id LIMIT 20;

\echo '############ CASE 2: ALL 200k customers (a report / export)'

\echo '=== A. correlated: 200k x 2 index lookups'
EXPLAIN (ANALYZE, BUFFERS)
SELECT count(*), sum(orders) FROM (
    SELECT c.id,
           (SELECT count(*)          FROM orders o WHERE o.customer_id = c.id) AS orders,
           (SELECT max(o.created_at) FROM orders o WHERE o.customer_id = c.id) AS last_order
    FROM customers c) t;

\echo '=== B. aggregate orders ONCE, then join: one pass over orders. Faster for "all rows", and it does not need the index'
EXPLAIN (ANALYZE, BUFFERS)
SELECT count(*), sum(orders) FROM (
    SELECT c.id, coalesce(s.orders, 0) AS orders, s.last_order
    FROM customers c
    LEFT JOIN (SELECT customer_id, count(*) AS orders, max(created_at) AS last_order
               FROM orders GROUP BY customer_id) s ON s.customer_id = c.id) t;

-- takeaway:
--   few rows returned (a page, one entity) -> correlated subquery / LATERAL, with an index on the FK
--   many rows (reports, batch jobs)        -> aggregate once + JOIN
--   correlated subquery WITHOUT an index on orders.customer_id = a full scan of orders PER ROW: never do it
