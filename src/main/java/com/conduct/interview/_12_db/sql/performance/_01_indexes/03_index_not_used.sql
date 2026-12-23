-- 01 / 03: "I have an index but Postgres doesn't use it". The usual reasons.
-- run: ./run.sh _01_indexes/03_index_not_used.sql
\timing on
DROP INDEX IF EXISTS idx_customers_lower_email, idx_orders_created_at, idx_customers_status, idx_customers_email_pattern;

\echo '=== 1. A function on the column. customers.email has a unique index, but lower(email) cannot use it'
EXPLAIN (ANALYZE, BUFFERS)
SELECT id FROM customers WHERE lower(email) = 'user777@example.com';

\echo '    FIX a: an expression index on exactly the same expression'
CREATE INDEX idx_customers_lower_email ON customers (lower(email));
EXPLAIN (ANALYZE, BUFFERS)
SELECT id FROM customers WHERE lower(email) = 'user777@example.com';
\echo '    FIX b: store emails lower-cased and query WHERE email = ? (or use the citext type)'

\echo '=== 2. Math / casts on the column. Make the condition "sargable": leave the column alone'
CREATE INDEX idx_orders_created_at ON orders (created_at);
\echo '    BAD: date(created_at) = ... -> Seq Scan'
EXPLAIN (ANALYZE, BUFFERS)
SELECT count(*) FROM orders WHERE date(created_at) = current_date - 10;
\echo '    GOOD: a range on the raw column -> Index Scan'
EXPLAIN (ANALYZE, BUFFERS)
SELECT count(*) FROM orders
WHERE created_at >= current_date - 10 AND created_at < current_date - 9;
\echo '    same idea: WHERE extract(year FROM created_at) = 2025 -> use created_at >= ''2025-01-01'' AND < ''2026-01-01'''

\echo '=== 3. LIKE with a leading % cannot use a B-tree'
CREATE INDEX idx_customers_email_pattern ON customers (email text_pattern_ops);   -- needed for LIKE ''abc%'' unless the DB collation is C
EXPLAIN (ANALYZE, BUFFERS) SELECT id FROM customers WHERE email LIKE 'user777%';  -- prefix: index works
EXPLAIN (ANALYZE, BUFFERS) SELECT id FROM customers WHERE email LIKE '%777@%';     -- contains: Seq Scan
\echo '    FIX for "contains" search: pg_trgm + GIN index, or a real search engine (Elasticsearch)'

\echo '=== 4. Low selectivity: the index exists, but the planner is RIGHT to ignore it'
CREATE INDEX idx_customers_status ON customers (status);
ANALYZE customers;
\echo '    status = active is 90% of rows: reading the whole table sequentially is cheaper -> Seq Scan'
EXPLAIN (ANALYZE, BUFFERS) SELECT max(name) FROM customers WHERE status = 'active';   -- name is not in the index, so the table must be read
\echo '    status = banned is 1% of rows: the index is used'
EXPLAIN (ANALYZE, BUFFERS) SELECT max(name) FROM customers WHERE status = 'banned';

\echo '=== 5. Type mismatch: comparing a bigint column with a numeric value'
EXPLAIN SELECT * FROM customers WHERE id = 42.0;  -- id is cast to numeric -> the PK index is NOT used
EXPLAIN SELECT * FROM customers WHERE id = 42;    -- the index is used
\echo '    in Java: make sure the JDBC parameter type matches the column (Long for bigint, not BigDecimal / String)'

\echo '=== 6. OR across different columns: often a Seq Scan. Separate indexes + BitmapOr, or rewrite as UNION'

DROP INDEX idx_customers_lower_email, idx_orders_created_at, idx_customers_status, idx_customers_email_pattern;
