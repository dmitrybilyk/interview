-- 02 / 05: CTE (WITH ...): since Postgres 12 a CTE used once is INLINED, like a subquery.
-- MATERIALIZED forces it to be computed first, completely, which blocks filter pushdown.
-- run: ./run.sh _02_joins_vs_subqueries/05_cte_materialized.sql
\timing on
CREATE INDEX IF NOT EXISTS idx_orders_customer_id ON orders (customer_id);

\echo '=== A. normal CTE: the filter customer_id = 1000 is pushed inside -> index scan'
EXPLAIN (ANALYZE, BUFFERS)
WITH customer_totals AS (
    SELECT customer_id, sum(total) AS spent FROM orders GROUP BY customer_id
)
SELECT * FROM customer_totals WHERE customer_id = 1000;

\echo '=== B. MATERIALIZED: aggregates ALL customers first, then filters'
EXPLAIN (ANALYZE, BUFFERS)
WITH customer_totals AS MATERIALIZED (
    SELECT customer_id, sum(total) AS spent FROM orders GROUP BY customer_id
)
SELECT * FROM customer_totals WHERE customer_id = 1000;

-- when MATERIALIZED helps: an expensive CTE used several times in the query, or to stop the planner
-- from making a bad choice. Before Postgres 12 every CTE behaved like B: old advice "CTEs are slow".
