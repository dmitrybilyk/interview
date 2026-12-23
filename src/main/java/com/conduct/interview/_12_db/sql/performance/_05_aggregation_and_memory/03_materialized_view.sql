-- 05 / 03: a dashboard query that is heavy by nature: precompute it
-- run: ./run.sh _05_aggregation_and_memory/03_materialized_view.sql
\timing on
DROP MATERIALIZED VIEW IF EXISTS sales_by_month_category;

\echo '=== revenue per month and product category: joins 6M items with orders and products every time'
EXPLAIN (ANALYZE, BUFFERS)
SELECT date_trunc('month', o.created_at) AS month, p.category, sum(i.quantity * i.price) AS revenue
FROM order_items i
JOIN orders o   ON o.id = i.order_id
JOIN products p ON p.id = i.product_id
WHERE o.status <> 'cancelled'
GROUP BY 1, 2;

\echo '=== precompute once (a materialized view is a table holding the query result)'
CREATE MATERIALIZED VIEW sales_by_month_category AS
SELECT date_trunc('month', o.created_at) AS month, p.category, sum(i.quantity * i.price) AS revenue
FROM order_items i
JOIN orders o   ON o.id = i.order_id
JOIN products p ON p.id = i.product_id
WHERE o.status <> 'cancelled'
GROUP BY 1, 2;
CREATE UNIQUE INDEX ON sales_by_month_category (month, category);   -- needed for REFRESH ... CONCURRENTLY

\echo '=== the dashboard now reads ~300 precomputed rows'
EXPLAIN (ANALYZE, BUFFERS)
SELECT * FROM sales_by_month_category WHERE month >= date_trunc('month', now()) - interval '1 year';

\echo '=== refresh (e.g. every hour from a scheduler). CONCURRENTLY = readers are not blocked during the refresh'
REFRESH MATERIALIZED VIEW CONCURRENTLY sales_by_month_category;

-- the data is as old as the last refresh: fine for dashboards and reports, not for "my balance".
-- alternatives: a summary table updated by the app/trigger, or a separate analytics DB (ClickHouse, BigQuery)
DROP MATERIALIZED VIEW sales_by_month_category;
