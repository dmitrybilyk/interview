-- terminal 2 (session B):
BEGIN;
UPDATE orders SET total = total + 1 WHERE id = 2;     -- step 2: B locks order 2
UPDATE orders SET total = total + 1 WHERE id = 1;     -- step 4: B waits for A -> deadlock
ROLLBACK;
-- FIX: always lock rows in the SAME order, e.g. sort the ids before updating:
--   UPDATE orders SET ... WHERE id IN (1, 2)   (one statement), or in Java: ids.stream().sorted()
-- and retry the transaction on SQLState 40P01 (deadlock) / 40001 (serialization failure)
