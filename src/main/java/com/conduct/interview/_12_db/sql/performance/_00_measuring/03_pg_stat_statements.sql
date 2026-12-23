-- 00 / 03: find the slowest queries of the whole DB (like an APM, but inside Postgres)
-- pg_stat_statements is enabled in docker-compose.yml (shared_preload_libraries)
-- run: ./run.sh _00_measuring/03_pg_stat_statements.sql

\echo '=== top 10 queries by TOTAL time (calls x mean): fix these first'
SELECT round(total_exec_time::numeric, 1)  AS total_ms,
       calls,
       round(mean_exec_time::numeric, 2)   AS mean_ms,
       rows,
       shared_blks_hit + shared_blks_read  AS pages,
       left(regexp_replace(query, '\s+', ' ', 'g'), 90) AS query
FROM pg_stat_statements
WHERE dbid = (SELECT oid FROM pg_database WHERE datname = current_database())
ORDER BY total_exec_time DESC
LIMIT 10;

\echo '=== tables read by Seq Scan a lot = a candidate for a missing index'
SELECT relname, seq_scan, seq_tup_read, idx_scan, n_live_tup
FROM pg_stat_user_tables
ORDER BY seq_tup_read DESC;

\echo '=== indexes that are never used: they only slow down writes (careful: stats are per-server since the last reset)'
SELECT s.relname AS table, s.indexrelname AS index, s.idx_scan,
       pg_size_pretty(pg_relation_size(s.indexrelid)) AS size
FROM pg_stat_user_indexes s
JOIN pg_index i ON i.indexrelid = s.indexrelid
WHERE s.idx_scan = 0 AND NOT i.indisprimary AND NOT i.indisunique
ORDER BY pg_relation_size(s.indexrelid) DESC;

\echo '=== cache hit ratio: should be > 99% for OLTP. Lower = the hot data does not fit into memory'
SELECT round(100.0 * sum(heap_blks_hit) / nullif(sum(heap_blks_hit) + sum(heap_blks_read), 0), 2) AS cache_hit_pct
FROM pg_statio_user_tables;

\echo '=== table and index sizes'
SELECT relname AS table,
       pg_size_pretty(pg_table_size(relid))   AS table_size,
       pg_size_pretty(pg_indexes_size(relid)) AS indexes_size
FROM pg_stat_user_tables ORDER BY pg_total_relation_size(relid) DESC;

-- start fresh before an experiment:
-- SELECT pg_stat_statements_reset();
