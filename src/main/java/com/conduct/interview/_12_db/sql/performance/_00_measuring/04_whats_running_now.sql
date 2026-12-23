-- 00 / 04: "the app is slow RIGHT NOW": what is running, what is waiting, who is blocking whom
-- run: ./run.sh _00_measuring/04_whats_running_now.sql

\echo '=== active queries, longest first'
SELECT pid, usename, state, wait_event_type, wait_event,
       now() - xact_start  AS tx_age,
       now() - query_start AS query_age,
       left(query, 80)     AS query
FROM pg_stat_activity
WHERE datname = current_database() AND pid <> pg_backend_pid()
ORDER BY xact_start NULLS LAST;

\echo '=== who blocks whom'
SELECT blocked.pid                  AS blocked_pid,
       left(blocked.query, 60)      AS blocked_query,
       blocking.pid                 AS blocking_pid,
       blocking.state               AS blocking_state,
       left(blocking.query, 60)     AS blocking_query
FROM pg_stat_activity blocked
JOIN LATERAL unnest(pg_blocking_pids(blocked.pid)) AS b(pid) ON true
JOIN pg_stat_activity blocking ON blocking.pid = b.pid;

-- stop a query:              SELECT pg_cancel_backend(<pid>);
-- kill the whole connection: SELECT pg_terminate_backend(<pid>);
