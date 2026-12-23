# 04. Pagination and ORDER BY ... LIMIT

| File | What | Measured |
|---|---|---|
| `01_offset_vs_keyset.sql` | `LIMIT 20 OFFSET n` vs keyset `WHERE (created_at, id) < (?, ?)` | page 1: 0.05 ms; **OFFSET 1 000 000: 342 ms**; keyset at the same position: **0.15 ms** |
| `02_order_by_limit_trap.sql` | the planner picks the index that matches ORDER BY and filters 1.9M rows | 968 ms; ORDER BY the filter column 0.6 ms; `ORDER BY id + 0` 19 ms |

## OFFSET vs keyset
`OFFSET 1000000` still **reads and throws away** 1 000 000 rows: deep pages get slower and slower. It also
shows duplicates or skips rows when data is inserted between page requests.

**Keyset (seek) pagination:** the client sends the last row it saw, and the next page starts after it:
```sql
SELECT id, created_at, total FROM orders
WHERE (created_at, id) < (:last_created_at, :last_id)   -- row comparison
ORDER BY created_at DESC, id DESC
LIMIT 20;
-- index: (created_at DESC, id DESC)
```
- Always add a **unique tie-breaker** (`id`) to the sort, otherwise rows with equal `created_at` are skipped or repeated.
- Trade-off: no "jump to page 734". It fits feeds, infinite scroll, APIs (`?after=cursor`) and batch jobs
  that walk a whole table.
- Spring Data: `Pageable` = OFFSET. Keyset: `Window<T>` + `ScrollPosition.keyset()` (Spring Data 3.1+), or a
  hand-written query like the one above.
- `count(*)` for "page 1 of N" is a full scan on every request (154 ms here). Show "next page" only, or an estimate.

## The ORDER BY + LIMIT trap
`WHERE created_at > now() - 30 days ORDER BY id LIMIT 500`: the planner walks the **primary key index**
(already in id order) and filters, expecting to find 500 matches soon. But recent orders are all at the
**end** of the id order, so it checked **1.9 million rows** (968 ms). **An index on `created_at` did not
change the plan:** the planner still thought the PK walk was cheaper.

Spot it: `Index Scan using <pk>` + a huge `Rows Removed by Filter` + `LIMIT`.
Fixes: order by the filter column if the business allows it (0.6 ms); or `ORDER BY id + 0`, so the PK
order can't be used (19 ms, leave a comment in the code); or an index on `(filter_col, sort_col)` when the
filter is an equality.
