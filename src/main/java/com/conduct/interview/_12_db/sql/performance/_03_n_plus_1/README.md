# 03. N+1 queries (the Java side)

**N+1** = 1 query loads N parents, then **one query per parent** loads its children. It's typical for JPA
lazy loading in a loop: `orders.forEach(o -> o.getItems().size())`. Each query is fast, but they add up,
and each one is a network **round trip**.

Run `NPlusOneDemo.main()` (needs `docker compose up -d`). It loads the latest 500 orders and their items,
adding a simulated 1 ms network latency per round trip (typical inside a cloud region):

| Approach | Queries | Measured |
|---|---|---|
| N+1, **no index** on `order_items.order_id` (only 20 orders!) | 21 | **4 671 ms** (each query scans 6M rows) |
| N+1 with the index | 501 | 852 ms |
| 1 + 1: `WHERE order_id = ANY(?)` | 2 | 24 ms |
| one JOIN | 1 | **6 ms** |

N+1 combined with a missing FK index is a disaster. Fixing only the index still leaves 500 round trips.

## How to spot it
- Hibernate: `spring.jpa.properties.hibernate.generate_statistics=true`; log SQL in tests and count statements.
  Tools like datasource-proxy or p6spy can **assert** the number of queries in a test.
- Postgres: in `pg_stat_statements` one statement with a huge `calls` and a tiny `mean_exec_time`
  (`_00_measuring/03_pg_stat_statements.sql`).

## Fixes in JPA / Hibernate
| Fix | SQL it produces | Use when |
|---|---|---|
| `JOIN FETCH` in JPQL: `select o from Order o join fetch o.items where ...` | one JOIN | you always need the children here |
| `@EntityGraph(attributePaths = "items")` on a repository method | one JOIN | the same, without writing JPQL |
| `hibernate.default_batch_fetch_size=100` (or `@BatchSize`) | 1 + N/100 queries with `IN (...)` | a global safety net, works with lazy loading |
| a DTO projection: `select new OrderDto(o.id, i.price) ...` | exactly the columns you need | read-only screens and APIs |

Careful: `JOIN FETCH` of a collection **plus** pagination makes Hibernate paginate in memory
(`HHH90003004` warning). Fetching two collections at once creates a cartesian product. For those cases,
use batch fetching or two queries.

Also: map `@ManyToOne(fetch = FetchType.LAZY)`. The default for `@ManyToOne` is EAGER, which causes
hidden extra queries.
