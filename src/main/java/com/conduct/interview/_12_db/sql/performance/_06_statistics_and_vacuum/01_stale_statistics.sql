-- 06 / 01: the planner decides by STATISTICS (row counts, value distribution). Stale stats -> bad plans
-- run: ./run.sh _06_statistics_and_vacuum/01_stale_statistics.sql
\timing on
CREATE INDEX IF NOT EXISTS idx_orders_customer_id ON orders (customer_id);
DROP TABLE IF EXISTS stats_demo;
CREATE TABLE stats_demo (id bigint, status text, payload text);
ALTER TABLE stats_demo SET (autovacuum_enabled = false);   -- so autovacuum does not fix it behind our back

INSERT INTO stats_demo SELECT g, 'done', md5(g::text) FROM generate_series(1, 1000000) g;
CREATE INDEX ON stats_demo (status);
ANALYZE stats_demo;

\echo '=== a bulk job inserts 300k "pending" rows. Statistics still say: 100% of rows are "done"'
INSERT INTO stats_demo SELECT g % 180000 + 1, 'pending', md5(g::text) FROM generate_series(1000001, 1300000) g;

\echo '=== join the pending rows with orders. Look at the estimate: "rows=1" on stats_demo, actual rows=300000'
\echo '    expecting 1 row, the planner picks a Nested Loop: 300 000 separate index lookups into orders'
EXPLAIN (ANALYZE)
SELECT count(*) FROM stats_demo s
JOIN orders o ON o.customer_id = s.id
WHERE s.status = 'pending';

\echo '=== FIX: ANALYZE (autovacuum does it too, but only after enough changes, and later)'
\echo '    now it knows there are 300k rows and picks a Hash Join: ~3x faster'
ANALYZE stats_demo;
EXPLAIN (ANALYZE)
SELECT count(*) FROM stats_demo s
JOIN orders o ON o.customer_id = s.id
WHERE s.status = 'pending';

\echo '=== what the planner knows about a column:'
SELECT attname, n_distinct, most_common_vals, most_common_freqs
FROM pg_stats WHERE tablename = 'stats_demo' AND attname = 'status';

\echo '=== when were tables last analyzed / vacuumed?'
SELECT relname, n_live_tup, n_mod_since_analyze, last_analyze, last_autoanalyze, last_autovacuum
FROM pg_stat_user_tables ORDER BY n_mod_since_analyze DESC LIMIT 5;

DROP TABLE stats_demo;
-- takeaways:
--  * "estimated rows=10, actual rows=300000" in EXPLAIN ANALYZE = statistics problem. Run ANALYZE first.
--  * after a big batch load / migration: run ANALYZE on the table yourself in the same job
--  * correlated columns (city + country): CREATE STATISTICS s ON city, country FROM t; ANALYZE t;
