-- 05 / 02: count(*) on a big table is ALWAYS a full scan in Postgres (MVCC: each row visibility must be checked)
-- run: ./run.sh _05_aggregation_and_memory/02_counting.sql
\timing on

\echo '=== exact count: scans all 6M rows (an Index Only Scan if there is a small index and the table is vacuumed)'
EXPLAIN (ANALYZE, BUFFERS) SELECT count(*) FROM order_items;

\echo '=== estimate from the statistics: instant, accurate after ANALYZE / autovacuum. Good for "about 6 million results"'
SELECT reltuples::bigint AS estimated_rows FROM pg_class WHERE relname = 'order_items';

\echo '=== estimate for a WHERE: take the planner row estimate (no execution). The function parses EXPLAIN output'
CREATE OR REPLACE FUNCTION count_estimate(query text) RETURNS bigint LANGUAGE plpgsql AS $$
DECLARE plan json;
BEGIN
    EXECUTE 'EXPLAIN (FORMAT JSON) ' || query INTO plan;
    RETURN (plan -> 0 -> 'Plan' ->> 'Plan Rows')::bigint;
END $$;
SELECT count_estimate('SELECT * FROM orders WHERE status = ''cancelled''') AS estimate,
       (SELECT count(*) FROM orders WHERE status = 'cancelled')            AS exact;

\echo '=== "do we have ANY?" -> EXISTS / LIMIT 1, never count(*) > 0'
EXPLAIN (ANALYZE) SELECT count(*) > 0 FROM orders WHERE status = 'cancelled';
EXPLAIN (ANALYZE) SELECT EXISTS (SELECT 1 FROM orders WHERE status = 'cancelled');
-- in Spring Data: existsByStatus(...) instead of countByStatus(...) > 0
