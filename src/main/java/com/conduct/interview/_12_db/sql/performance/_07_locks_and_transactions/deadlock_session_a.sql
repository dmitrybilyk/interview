-- deadlock, by hand: open two terminals
--   terminal 1: docker compose exec db psql -U perf -d shop      terminal 2: the same
-- run the steps in the order of the numbers, alternating terminals
-- terminal 1 (session A):
BEGIN;
UPDATE orders SET total = total + 1 WHERE id = 1;     -- step 1: A locks order 1
-- (now do step 2 in terminal 2)
UPDATE orders SET total = total + 1 WHERE id = 2;     -- step 3: A waits for B (B holds order 2)
-- after ~1 s (deadlock_timeout) Postgres kills ONE of them: "ERROR: deadlock detected"
ROLLBACK;
