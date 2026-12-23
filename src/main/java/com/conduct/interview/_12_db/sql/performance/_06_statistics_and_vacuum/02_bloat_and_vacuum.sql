-- 06 / 02: MVCC: an UPDATE writes a NEW row version, the old one stays as a "dead tuple" until VACUUM.
-- Mass updates without vacuum = a bloated table: more pages to read for the same data.
-- run: ./run.sh _06_statistics_and_vacuum/02_bloat_and_vacuum.sql
\timing on
DROP TABLE IF EXISTS bloat_demo;
CREATE TABLE bloat_demo (id bigint PRIMARY KEY, counter int, payload text);
ALTER TABLE bloat_demo SET (autovacuum_enabled = false);
INSERT INTO bloat_demo SELECT g, 0, md5(g::text) FROM generate_series(1, 500000) g;
VACUUM ANALYZE bloat_demo;

\echo '=== fresh table'
SELECT pg_size_pretty(pg_table_size('bloat_demo')) AS size;
EXPLAIN (ANALYZE, BUFFERS) SELECT sum(counter) FROM bloat_demo;

\echo '=== update every row 4 times (like a job that touches all rows, or a "last_seen" column updated constantly)'
UPDATE bloat_demo SET counter = counter + 1;
UPDATE bloat_demo SET counter = counter + 1;
UPDATE bloat_demo SET counter = counter + 1;
UPDATE bloat_demo SET counter = counter + 1;

\echo '=== 500k live rows, but 2M dead ones. 5x bigger, the same query reads 5x more pages'
SELECT n_live_tup, n_dead_tup FROM pg_stat_user_tables WHERE relname = 'bloat_demo';
SELECT pg_size_pretty(pg_table_size('bloat_demo')) AS size;
EXPLAIN (ANALYZE, BUFFERS) SELECT sum(counter) FROM bloat_demo;

\echo '=== VACUUM: marks dead tuples as free space for reuse. Does NOT shrink the file, does not lock the table'
VACUUM bloat_demo;
SELECT n_live_tup, n_dead_tup FROM pg_stat_user_tables WHERE relname = 'bloat_demo';
SELECT pg_size_pretty(pg_table_size('bloat_demo')) AS size_after_vacuum;

\echo '=== VACUUM FULL: rewrites the table compactly. Shrinks it, but takes an EXCLUSIVE lock (no reads/writes) for the whole time'
VACUUM FULL bloat_demo;
SELECT pg_size_pretty(pg_table_size('bloat_demo')) AS size_after_vacuum_full;
EXPLAIN (ANALYZE, BUFFERS) SELECT sum(counter) FROM bloat_demo;
-- in production use pg_repack instead of VACUUM FULL: same result, without the long lock

DROP TABLE bloat_demo;
-- takeaways:
--  * autovacuum must stay ON. For hot tables make it run more often:
--      ALTER TABLE orders SET (autovacuum_vacuum_scale_factor = 0.02);   -- default 0.2 = after 20% changed
--  * a long-running transaction (or "idle in transaction") blocks vacuum from removing ANY dead rows
--    newer than its start, in the whole DB. See _07_locks_and_transactions
--  * avoid "UPDATE all rows" jobs; update in batches with a WHERE and let autovacuum keep up
