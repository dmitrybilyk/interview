#!/usr/bin/env bash
# Locks need several sessions at once. This script opens them in parallel and shows what happens.
# run: ./_07_locks_and_transactions/lock_demo.sh [1|2|3|4]     (no argument = all scenarios)
set -uo pipefail
cd "$(dirname "$0")/.."
sql()  { docker compose exec -T db psql -U perf -d shop -X -q -c "$1"; }       # foreground session
bg()   { docker compose exec -T db psql -U perf -d shop -X -q -c "$1" >/dev/null 2>&1 & }   # background session
watch_locks() {
  sql "SELECT pid, state, wait_event_type AS waits_for, left(query, 55) AS query,
              pg_blocking_pids(pid) AS blocked_by
       FROM pg_stat_activity
       WHERE datname = 'shop' AND pid <> pg_backend_pid() AND query NOT ILIKE '%pg_stat_activity%'
       ORDER BY query_start;"
}

scenario1() {
  echo; echo "######## 1. Row lock: two transactions update the same row"
  echo "session A: BEGIN; UPDATE orders ... WHERE id = 1; then 'works' for 6 s (all sessions roll back, data is not changed)"
  bg "BEGIN; UPDATE orders SET status = 'paid' WHERE id = 1; SELECT pg_sleep(6); ROLLBACK;"
  sleep 1
  echo "session B: UPDATE the same row -> waits for A (in background)"
  bg "BEGIN; UPDATE orders SET status = 'shipped' WHERE id = 1; ROLLBACK;"
  sleep 1
  echo "--- what Postgres shows: B waits for a 'Lock', blocked_by = A's pid"
  watch_locks
  echo "--- session C with lock_timeout = 1s: fails fast instead of hanging"
  sql "SET lock_timeout = '1s'; BEGIN; UPDATE orders SET status = 'new' WHERE id = 1; ROLLBACK;"
  wait
  echo "takeaway: keep transactions SHORT. No HTTP calls / file uploads / user input inside a @Transactional method"
}

scenario2() {
  echo; echo "######## 2. The migration that takes the whole table down: ALTER TABLE waits, and everyone waits behind it"
  echo "session A: a long read (a report) on orders, 6 s"
  bg "BEGIN; SELECT count(*) FROM orders; SELECT pg_sleep(6); COMMIT;"
  sleep 1
  echo "session B: ALTER TABLE orders ADD COLUMN ... needs an ACCESS EXCLUSIVE lock -> waits for A"
  bg "ALTER TABLE orders ADD COLUMN tmp_col int;"
  sleep 1
  echo "session C: a simple SELECT by primary key ... now waits behind B's queued lock!"
  bg "SELECT * FROM orders WHERE id = 42;"
  sleep 1
  watch_locks
  wait
  sql "ALTER TABLE orders DROP COLUMN IF EXISTS tmp_col;"
  echo "--- FIX: migrations set a lock_timeout and retry, so they give up instead of blocking all traffic:"
  echo "    SET lock_timeout = '3s'; ALTER TABLE ...;"
  echo "    and indexes on live tables: CREATE INDEX CONCURRENTLY (does not block writes; can't run inside a transaction)"
  echo "    (Flyway: one migration per statement with CONCURRENTLY; Liquibase: runInTransaction=false)"
}

scenario3() {
  echo; echo "######## 3. A job queue with SELECT ... FOR UPDATE SKIP LOCKED"
  sql "DROP TABLE IF EXISTS jobs; CREATE TABLE jobs (id serial PRIMARY KEY, status text DEFAULT 'new', worker text);
       INSERT INTO jobs (status) SELECT 'new' FROM generate_series(1, 10);"
  take="UPDATE jobs SET status = 'running', worker = '%s'
        WHERE id IN (SELECT id FROM jobs WHERE status = 'new' ORDER BY id LIMIT 3 FOR UPDATE SKIP LOCKED)
        RETURNING id;"
  echo "3 workers start at the same time, each takes 3 jobs. Each worker holds its transaction for 2 s"
  for w in w1 w2 w3; do
    bg "BEGIN; $(printf "$take" $w) SELECT pg_sleep(2); COMMIT;"
  done
  wait
  sql "SELECT worker, array_agg(id ORDER BY id) AS jobs FROM jobs GROUP BY worker ORDER BY worker;"
  echo "no job was taken twice, nobody waited: locked rows are skipped. Without SKIP LOCKED workers 2 and 3 would wait for 1"
  sql "DROP TABLE jobs;"
}

scenario4() {
  echo; echo "######## 4. A forgotten open transaction ('idle in transaction') stops VACUUM from cleaning up"
  sql "DROP TABLE IF EXISTS vac_demo; CREATE TABLE vac_demo AS SELECT g AS id, 0 AS n FROM generate_series(1, 100000) g;"
  echo "session A: BEGIN ISOLATION LEVEL REPEATABLE READ; SELECT ...; then does nothing for 8 s (like a leaked connection)"
  bg "BEGIN ISOLATION LEVEL REPEATABLE READ; SELECT count(*) FROM vac_demo; SELECT pg_sleep(8); COMMIT;"
  sleep 1
  sql "UPDATE vac_demo SET n = 1;"
  echo "--- VACUUM while A is open: the 100k dead rows are 'not yet removable' (A might still need them)"
  sql "VACUUM (VERBOSE) vac_demo;" 2>&1 | grep -E "tuples:|removable"
  wait
  echo "--- VACUUM after A committed:"
  sql "VACUUM (VERBOSE) vac_demo;" 2>&1 | grep -E "tuples:|removable"
  sql "DROP TABLE vac_demo;"
  echo "find them: SELECT pid, now() - xact_start, state FROM pg_stat_activity WHERE state = 'idle in transaction';"
  echo "protect:   idle_in_transaction_session_timeout = '60s'  (server or role setting)"
}

case "${1:-all}" in
  1) scenario1 ;; 2) scenario2 ;; 3) scenario3 ;; 4) scenario4 ;;
  *) scenario1; scenario2; scenario3; scenario4 ;;
esac
