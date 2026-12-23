-- Demo shop schema. Runs automatically on the first start of the container.
-- On purpose: NO indexes except primary keys and the unique email.
-- Postgres does NOT index foreign key columns by itself, which is one of the lessons.

CREATE EXTENSION IF NOT EXISTS pg_stat_statements;

CREATE TABLE customers (
    id          bigint,
    email       text        NOT NULL,
    name        text        NOT NULL,
    country     text        NOT NULL,   -- skewed: most customers are from a few countries
    status      text        NOT NULL,   -- skewed: 'active' 90%, 'inactive' 9%, 'banned' 1%
    created_at  timestamptz NOT NULL
);

CREATE TABLE products (
    id          bigint,
    name        text           NOT NULL,
    category    text           NOT NULL,
    price       numeric(10, 2) NOT NULL
);

CREATE TABLE orders (
    id           bigint,
    customer_id  bigint,                     -- NULL = guest checkout (about 1%), used in the NOT IN trap
    status       text           NOT NULL,    -- skewed: 'delivered' most, 'new' few
    total        numeric(12, 2) NOT NULL,
    created_at   timestamptz    NOT NULL,    -- grows with id, like real append-only data
    comment      text
);

CREATE TABLE order_items (
    id          bigint,
    order_id    bigint         NOT NULL,
    product_id  bigint         NOT NULL,
    quantity    int            NOT NULL,
    price       numeric(10, 2) NOT NULL
);
