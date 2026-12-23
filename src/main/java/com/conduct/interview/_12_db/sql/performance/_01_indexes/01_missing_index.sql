-- 01 / 01: the #1 problem, a missing index. Also: Postgres does NOT index foreign keys by itself.
-- run: ./run.sh _01_indexes/01_missing_index.sql
\timing on
DROP INDEX IF EXISTS idx_orders_customer_id;

\echo '=== BEFORE: orders of one customer. No index on orders.customer_id -> Seq Scan of 2M rows'
EXPLAIN (ANALYZE, BUFFERS)
SELECT id, status, total FROM orders WHERE customer_id = 1000;

\echo '=== deleting a customer is slow too: the FK check scans orders for rows that reference it'
BEGIN;
INSERT INTO customers (id, email, name, country, status, created_at)
VALUES (999999, 'tmp@x.com', 'tmp', 'UA', 'active', now());
EXPLAIN (ANALYZE) DELETE FROM customers WHERE id = 999999;   -- see "Trigger for constraint orders_customer_fk: time=..."
ROLLBACK;

\echo '=== FIX: index the FK column'
CREATE INDEX idx_orders_customer_id ON orders (customer_id);

\echo '=== AFTER: Bitmap/Index Scan, a few pages instead of thousands'
EXPLAIN (ANALYZE, BUFFERS)
SELECT id, status, total FROM orders WHERE customer_id = 1000;

BEGIN;
INSERT INTO customers (id, email, name, country, status, created_at)
VALUES (999999, 'tmp@x.com', 'tmp', 'UA', 'active', now());
EXPLAIN (ANALYZE) DELETE FROM customers WHERE id = 999999;
ROLLBACK;

\echo '=== every FK column without an index in this DB:'
SELECT c.conrelid::regclass AS table, a.attname AS fk_column
FROM pg_constraint c
JOIN pg_attribute a ON a.attrelid = c.conrelid AND a.attnum = c.conkey[1]
WHERE c.contype = 'f'
  AND NOT EXISTS (SELECT 1 FROM pg_index i
                  WHERE i.indrelid = c.conrelid AND i.indkey[0] = c.conkey[1]);

-- the index stays: later lessons use it. To start over: DROP INDEX idx_orders_customer_id;
