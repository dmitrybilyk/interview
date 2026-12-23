-- 02 / 01: "customers who bought a book in the last 30 days": IN vs EXISTS vs JOIN
-- run: ./run.sh _02_joins_vs_subqueries/01_in_exists_join.sql
\timing on
CREATE INDEX IF NOT EXISTS idx_orders_customer_id ON orders (customer_id);
CREATE INDEX IF NOT EXISTS idx_items_order_id     ON order_items (order_id);
CREATE INDEX IF NOT EXISTS idx_orders_created_at  ON orders (created_at);
ANALYZE orders, order_items;

\echo '=== A. IN (subquery): Postgres turns it into a SEMI JOIN (stops at the first match per customer)'
EXPLAIN (ANALYZE, BUFFERS)
SELECT count(*) FROM customers c
WHERE c.id IN (SELECT o.customer_id FROM orders o
               WHERE o.created_at > now() - interval '30 days');

\echo '=== B. EXISTS: the same plan as IN. Modern Postgres treats them the same'
EXPLAIN (ANALYZE, BUFFERS)
SELECT count(*) FROM customers c
WHERE EXISTS (SELECT 1 FROM orders o
              WHERE o.customer_id = c.id AND o.created_at > now() - interval '30 days');

\echo '=== C. JOIN: returns a row PER ORDER, so a customer with 3 orders appears 3 times -> needs DISTINCT'
\echo '    here the time is similar, but the JOIN builds all 55k order rows and then removes duplicates.'
\echo '    The more matches per row (e.g. order_items), the more wasted work. And forgetting DISTINCT = wrong counts'
EXPLAIN (ANALYZE, BUFFERS)
SELECT count(DISTINCT c.id) FROM customers c
JOIN orders o ON o.customer_id = c.id
WHERE o.created_at > now() - interval '30 days';

\echo '=== D. When you need columns from BOTH tables, JOIN is the right tool (no DISTINCT needed)'
EXPLAIN (ANALYZE, BUFFERS)
SELECT c.name, o.id, o.total FROM customers c
JOIN orders o ON o.customer_id = c.id
WHERE o.created_at > now() - interval '1 day';

-- takeaway: "only rows of A that have a match in B" -> EXISTS (or IN). "columns from A and B" -> JOIN.
