-- 02 / 02: "customers who never ordered": NOT IN vs NOT EXISTS vs LEFT JOIN ... IS NULL
-- NOT IN is WRONG with NULLs and can be EXTREMELY slow. Use NOT EXISTS.
-- run: ./run.sh _02_joins_vs_subqueries/02_not_in_trap.sql
\timing on
CREATE INDEX IF NOT EXISTS idx_orders_customer_id ON orders (customer_id);

\echo '=== orders.customer_id has NULLs (guest checkouts):'
SELECT count(*) AS guest_orders FROM orders WHERE customer_id IS NULL;

\echo '=== A. NOT EXISTS: the correct answer, as a fast Hash Anti Join'
EXPLAIN (ANALYZE, BUFFERS)
SELECT count(*) FROM customers c
WHERE NOT EXISTS (SELECT 1 FROM orders o WHERE o.customer_id = c.id);
SELECT count(*) AS never_ordered_not_exists FROM customers c
WHERE NOT EXISTS (SELECT 1 FROM orders o WHERE o.customer_id = c.id);

\echo '=== B. LEFT JOIN ... IS NULL: the same Anti Join plan, the same result'
EXPLAIN (ANALYZE, BUFFERS)
SELECT count(*) FROM customers c
LEFT JOIN orders o ON o.customer_id = c.id
WHERE o.id IS NULL;

\echo '=== C. NOT IN bug #1, wrong result: x NOT IN (1, 2, NULL) = x<>1 AND x<>2 AND x<>NULL = NULL, never true'
\echo '    (subquery limited to the last 90 days so it runs fast; it still contains guest orders with NULL)'
SELECT count(*) AS never_ordered_not_in_returns_0 FROM customers c
WHERE c.id NOT IN (SELECT customer_id FROM orders WHERE created_at > now() - interval '90 days');

\echo '=== D. NOT IN bug #2, speed: Postgres cannot make it an anti join. It is a "hashed SubPlan" only if the'
\echo '    subquery result fits into work_mem (4MB here). Otherwise: for EACH customer, scan the subquery result.'
\echo '    200k customers x 2M orders. Stopped after 10 s by statement_timeout (it would run for many minutes):'
\set ON_ERROR_STOP 0
SET statement_timeout = '10s';
SELECT count(*) FROM customers c
WHERE c.id NOT IN (SELECT customer_id FROM orders WHERE customer_id IS NOT NULL);
RESET statement_timeout;
\set ON_ERROR_STOP 1

\echo '    the plan shows why: "SubPlan" (not hashed) with Materialize = a nested loop over 2M rows per customer'
EXPLAIN
SELECT count(*) FROM customers c
WHERE c.id NOT IN (SELECT customer_id FROM orders WHERE customer_id IS NOT NULL);

\echo '    with more work_mem the subplan is hashed and it is fast again: fragile, it depends on data size!'
SET work_mem = '256MB';
EXPLAIN (ANALYZE)
SELECT count(*) FROM customers c
WHERE c.id NOT IN (SELECT customer_id FROM orders WHERE customer_id IS NOT NULL);
RESET work_mem;

-- takeaway: never NOT IN (subquery). Use NOT EXISTS: correct with NULLs and always an anti join.
-- NOT IN with a short constant list (WHERE status NOT IN ('new', 'cancelled')) is fine.
