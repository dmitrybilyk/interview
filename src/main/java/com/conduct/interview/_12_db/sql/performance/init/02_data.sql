-- Generates the demo data. Change the numbers below for a smaller/bigger DB, then:
--   docker compose down -v && docker compose up -d
\set customers 200000
\set products  10000
\set orders    2000000
-- order_items: 1..5 per order, about 6M rows

\timing on
SELECT setseed(0.42);   -- the same "random" data on every machine

-- tables are loaded without PK / FK first, and constraints are added afterwards: that's much faster
INSERT INTO customers (id, email, name, country, status, created_at)
SELECT g,
       'user' || g || '@example.com',
       'Customer ' || g,
       (ARRAY['UA','UA','UA','PL','PL','DE','DE','US','GB','FR','ES','IT','NL','SE','CZ'])[1 + floor(random() * 15)::int],
       CASE WHEN random() < 0.90 THEN 'active' WHEN random() < 0.9 THEN 'inactive' ELSE 'banned' END,
       now() - interval '5 years' + (g::double precision / :customers) * interval '5 years'
FROM generate_series(1, :customers) g;

INSERT INTO products (id, name, category, price)
SELECT g,
       'Product ' || g,
       (ARRAY['books','electronics','clothes','toys','food','sport','home','beauty'])[1 + floor(random() * 8)::int],
       round((5 + random() * 495)::numeric, 2)
FROM generate_series(1, :products) g;

-- orders: created_at grows with id (3 years); ~10% of customers never order (ids above 90% of the range)
INSERT INTO orders (id, customer_id, status, total, created_at, comment)
SELECT g,
       CASE WHEN random() < 0.01 THEN NULL
            ELSE 1 + floor(power(random(), 1.3) * (:customers * 0.9))::bigint END,  -- some customers order a lot
       CASE WHEN r < 0.70 THEN 'delivered'
            WHEN r < 0.85 THEN 'shipped'
            WHEN r < 0.95 THEN 'paid'
            WHEN r < 0.98 THEN 'cancelled'
            ELSE 'new' END,
       round((10 + random() * 990)::numeric, 2),
       now() - interval '3 years' + (g::double precision / :orders) * interval '3 years',
       CASE WHEN random() < 0.2 THEN 'please call before delivery #' || g END
FROM (SELECT g, random() AS r FROM generate_series(1, :orders) g) s;

INSERT INTO order_items (id, order_id, product_id, quantity, price)
SELECT row_number() OVER (),
       o.id,
       1 + floor(random() * :products)::bigint,
       1 + floor(random() * 4)::int,
       round((5 + random() * 495)::numeric, 2)
FROM orders o
CROSS JOIN LATERAL generate_series(1, 1 + (o.id % 5)::int) AS n;

ALTER TABLE customers   ADD PRIMARY KEY (id);
ALTER TABLE customers   ADD CONSTRAINT customers_email_key UNIQUE (email);
ALTER TABLE products    ADD PRIMARY KEY (id);
ALTER TABLE orders      ADD PRIMARY KEY (id);
ALTER TABLE order_items ADD PRIMARY KEY (id);
ALTER TABLE orders      ADD CONSTRAINT orders_customer_fk FOREIGN KEY (customer_id) REFERENCES customers (id);
ALTER TABLE order_items ADD CONSTRAINT items_order_fk     FOREIGN KEY (order_id)    REFERENCES orders (id);
ALTER TABLE order_items ADD CONSTRAINT items_product_fk   FOREIGN KEY (product_id)  REFERENCES products (id);

VACUUM ANALYZE;

SELECT relname AS table, n_live_tup AS rows, pg_size_pretty(pg_total_relation_size(relid)) AS size
FROM pg_stat_user_tables ORDER BY n_live_tup DESC;

SELECT pg_stat_statements_reset();   -- lessons start with clean query stats
