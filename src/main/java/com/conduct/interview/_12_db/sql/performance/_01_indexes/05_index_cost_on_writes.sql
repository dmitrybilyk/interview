-- 01 / 05: indexes are not free. Every INSERT/UPDATE/DELETE updates every index.
-- run: ./run.sh _01_indexes/05_index_cost_on_writes.sql
\timing on
DROP TABLE IF EXISTS write_test;
CREATE TABLE write_test (id bigint, a int, b int, c text, d timestamptz);

\echo '=== insert 500k rows, no indexes'
INSERT INTO write_test SELECT g, g % 1000, g % 77, md5(g::text), now() FROM generate_series(1, 500000) g;
TRUNCATE write_test;

CREATE INDEX ON write_test (id);
CREATE INDEX ON write_test (a);
CREATE INDEX ON write_test (b);
CREATE INDEX ON write_test (c);
CREATE INDEX ON write_test (d);
\echo '=== the same insert with 5 indexes: compare the time'
INSERT INTO write_test SELECT g, g % 1000, g % 77, md5(g::text), now() FROM generate_series(1, 500000) g;

\echo '=== for big one-time loads: drop indexes, load, create indexes again (creating once is cheaper than updating 500k times)'
DROP TABLE write_test;
