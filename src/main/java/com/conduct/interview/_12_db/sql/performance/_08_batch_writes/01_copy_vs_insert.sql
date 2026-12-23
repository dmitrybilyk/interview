-- 08 / 01: bulk loading inside Postgres: COPY is the fastest way to load many rows
-- run: ./run.sh _08_batch_writes/01_copy_vs_insert.sql
\timing on
DROP TABLE IF EXISTS load_test;
CREATE TABLE load_test (id bigint PRIMARY KEY, name text, amount numeric(10, 2));

\echo '=== prepare a CSV with 1M rows (inside the container)'
COPY (SELECT g, 'name ' || g, (g % 1000) / 100.0 FROM generate_series(1, 1000000) g) TO '/tmp/rows.csv' WITH (FORMAT csv);

\echo '=== COPY 1M rows from the CSV'
COPY load_test FROM '/tmp/rows.csv' WITH (FORMAT csv);
TRUNCATE load_test;

\echo '=== INSERT ... SELECT 1M rows (already in the DB, no parsing): similar speed'
INSERT INTO load_test SELECT g, 'name ' || g, (g % 1000) / 100.0 FROM generate_series(1, 1000000) g;
TRUNCATE load_test;

\echo '=== UPSERT: insert or update in one statement (instead of SELECT, then INSERT or UPDATE from Java)'
INSERT INTO load_test VALUES (1, 'first', 1.00);
INSERT INTO load_test VALUES (1, 'second', 2.00)
ON CONFLICT (id) DO UPDATE SET name = excluded.name, amount = excluded.amount;
SELECT * FROM load_test;

\echo '=== UPDATE / DELETE millions of rows: do it in batches, so locks are short and autovacuum keeps up'
INSERT INTO load_test SELECT g, 'name ' || g, 0 FROM generate_series(2, 300000) g;
-- one batch (repeat until 0 rows are updated; in Java: a loop, in SQL: a procedure with COMMIT)
UPDATE load_test SET amount = 1
WHERE id IN (SELECT id FROM load_test WHERE amount = 0 LIMIT 50000);

DROP TABLE load_test;
-- from Java, COPY is available via org.postgresql.copy.CopyManager:
--   new CopyManager(con.unwrap(BaseConnection.class)).copyIn("COPY t FROM STDIN WITH (FORMAT csv)", reader);
