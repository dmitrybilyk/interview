# 02. Joins vs subqueries

Short answer: **modern Postgres rewrites many subqueries into joins**, so "JOIN is always faster" is a myth.
What matters is the *shape* of the query, NULLs, and how many rows you return.

| File | Question | Measured |
|---|---|---|
| `01_in_exists_join.sql` | IN vs EXISTS vs JOIN + DISTINCT | IN and EXISTS: **the same plan** (semi join), ~91-95 ms. JOIN + DISTINCT 77 ms here, but it builds all 55k rows first |
| `02_not_in_trap.sql` | NOT IN vs NOT EXISTS vs LEFT JOIN IS NULL | NOT EXISTS **270 ms, correct (20 003)**. NOT IN: **0 rows** (NULL bug), and > 10 s (cancelled) with default memory |
| `03_correlated_subquery.sql` | subquery in SELECT vs GROUP BY vs LATERAL | a page of 20: correlated 33 ms / LATERAL 24 ms vs GROUP BY **383 ms**. All 200k rows: correlated 834 ms vs aggregate-once 603 ms |
| `04_top_n_per_group.sql` | latest order per customer: window vs DISTINCT ON vs LATERAL | no index: ~3.1 s. With `(customer_id, created_at DESC)`: DISTINCT ON 688 ms, LATERAL 567 ms; top-3 for a page: 0.19 ms |
| `05_cte_materialized.sql` | CTE inlined vs `MATERIALIZED` | inlined 0.17 ms, materialized **2 179 ms** |

## Rules
| You want | Use | Why |
|---|---|---|
| rows of A that **have** a match in B | `EXISTS` (or `IN`) | semi join: stops at the first match, no duplicates |
| rows of A that have **no** match in B | **`NOT EXISTS`** | anti join, correct with NULLs |
| columns from A **and** B | `JOIN` | that's what joins are for |
| a few rows + their aggregates (a page) | correlated subquery / `LATERAL` + FK index | only computes the rows you return |
| all rows + aggregates (report) | aggregate once in a subquery, then `JOIN` | one pass over the big table |
| top-N per group | `LATERAL (... ORDER BY ... LIMIT n)` + a matching index | jumps into the index per group |

## The NOT IN trap
`x NOT IN (1, 2, NULL)` is `x <> 1 AND x <> 2 AND x <> NULL`. The last part is `NULL`, so the whole condition
is never true and **the query returns no rows**. Postgres also can't turn `NOT IN (subquery)` into an anti join.
If the subquery result doesn't fit into `work_mem`, it re-scans the subquery for every outer row. Here that
didn't finish in 10 s (vs 0.27 s for NOT EXISTS). With `work_mem = 256MB` it took 1.2 s: still slower, and
fragile, because the speed depends on the data size. **Never use `NOT IN (SELECT ...)`.** A constant list
(`status NOT IN ('new', 'cancelled')`) is fine.

## "It depends on the planner": check the plan
In `03_correlated_subquery.sql`, `JOIN + GROUP BY ... ORDER BY c.id LIMIT 20` was **fast** (2.7 ms): the planner
walked both indexes in id order and stopped after 20 groups. Ordering by an unindexed column made it 10x slower.
Rules of thumb are a starting point; `EXPLAIN ANALYZE` is the answer.

## CTE (`WITH`)
Since Postgres 12, a CTE that is used once is **inlined** like a subquery, so filters are pushed inside it.
`WITH x AS MATERIALIZED (...)` computes the whole CTE first. Here that meant aggregating all 2M orders to
return one customer. The old advice "CTEs are slow in Postgres" is from before version 12.
