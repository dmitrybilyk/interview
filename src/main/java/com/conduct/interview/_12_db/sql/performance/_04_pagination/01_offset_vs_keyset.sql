-- 04 / 01: OFFSET pagination gets slower with every page. Keyset ("seek") pagination does not.
-- run: ./run.sh _04_pagination/01_offset_vs_keyset.sql
\timing on
CREATE INDEX IF NOT EXISTS idx_orders_created_id ON orders (created_at DESC, id DESC);
ANALYZE orders;

\echo '=== OFFSET, page 1: fast'
EXPLAIN (ANALYZE, BUFFERS)
SELECT id, created_at, total FROM orders
ORDER BY created_at DESC, id DESC
LIMIT 20 OFFSET 0;

\echo '=== OFFSET, page 50 000: reads and THROWS AWAY 1 000 000 rows to return 20'
EXPLAIN (ANALYZE, BUFFERS)
SELECT id, created_at, total FROM orders
ORDER BY created_at DESC, id DESC
LIMIT 20 OFFSET 1000000;

\echo '=== KEYSET: "give me 20 rows after the last one I saw". The client sends the last (created_at, id) back'
\echo '    take the last row of some page as the cursor:'
SELECT created_at AS last_created_at, id AS last_id FROM orders
ORDER BY created_at DESC, id DESC LIMIT 1 OFFSET 999999 \gset

EXPLAIN (ANALYZE, BUFFERS)
SELECT id, created_at, total FROM orders
WHERE (created_at, id) < (:'last_created_at'::timestamptz, :last_id)   -- row comparison, uses the index
ORDER BY created_at DESC, id DESC
LIMIT 20;

\echo '=== same speed on page 1 and on page 50 000: it jumps straight into the index'
-- why id in the key: created_at is not unique. Without a unique tie-breaker, rows with the same
-- created_at could be skipped or shown twice between pages.
-- cost of keyset: no "jump to page 734", only next/previous. Fine for feeds, infinite scroll, APIs, batch jobs.
-- Spring Data: Pageable = OFFSET. Keyset: WHERE ... > :last ORDER BY ... LIMIT, or Spring Data 3.1 ScrollPosition.keyset()

\echo '=== and count(*) for "page 1 of 100 000" is a full scan on every request. Show "next" only, or an estimate (see _05)'
EXPLAIN (ANALYZE) SELECT count(*) FROM orders;
