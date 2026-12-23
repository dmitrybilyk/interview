# 07. Locks and transactions

Run `./_07_locks_and_transactions/lock_demo.sh` (all scenarios) or `lock_demo.sh 2` (one).
It opens several sessions in parallel and shows `pg_stat_activity` while they wait.
All sessions roll back, so the data is not changed.

| Scenario | What you see |
|---|---|
| 1. two UPDATEs of the same row | B waits (`wait_event_type = Lock`, `blocked_by = {A}`); C with `lock_timeout = 1s` fails fast |
| 2. **ALTER TABLE behind a long read** | ALTER waits for the report, then **a simple `SELECT ... WHERE id = 42` waits behind the ALTER**. The whole table is down |
| 3. job queue with `FOR UPDATE SKIP LOCKED` | 3 workers take 3 jobs each at the same time: no duplicates, no waiting |
| 4. an open REPEATABLE READ transaction | VACUUM: `100000 are dead but not yet removable`; after it commits: `100000 removed` |

Deadlock by hand: `deadlock_session_a.sql` + `deadlock_session_b.sql` in two terminals.

## Rules
- **Short transactions.** A transaction holds its row locks and its snapshot until commit. No HTTP calls,
  file processing or "wait for the user" inside `@Transactional`.
- **Migrations on live tables:**
  - `SET lock_timeout = '3s'` before `ALTER TABLE`, and retry. A failed migration is better than a down service.
  - `CREATE INDEX CONCURRENTLY` (it can't run inside a transaction block: in Flyway put it in its own migration).
  - Since Postgres 11, `ADD COLUMN ... DEFAULT <constant>` is instant. Changing a column type rewrites the table.
- **Queues in Postgres:** `SELECT ... FOR UPDATE SKIP LOCKED LIMIT n`, plus a partial index on the "new" status.
- **Deadlocks:** lock rows in the **same order** everywhere (sort ids), and retry on SQLState `40P01`.
- **Protect the DB from leaks:** `idle_in_transaction_session_timeout = '60s'` and `statement_timeout`.
- **Find blockers right now:** `_00_measuring/04_whats_running_now.sql`; cancel with `pg_cancel_backend(pid)`.
