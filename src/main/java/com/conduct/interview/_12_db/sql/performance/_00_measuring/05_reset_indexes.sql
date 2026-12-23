-- 00 / 05: back to the starting point: drop every index the lessons created (PK / unique constraints stay)
-- run: ./run.sh _00_measuring/05_reset_indexes.sql
DO $$
DECLARE r record;
BEGIN
    FOR r IN
        SELECT i.indexrelid::regclass AS idx
        FROM pg_index i
        JOIN pg_class t ON t.oid = i.indrelid
        JOIN pg_namespace n ON n.oid = t.relnamespace
        WHERE n.nspname = 'public'
          AND NOT EXISTS (SELECT 1 FROM pg_constraint c WHERE c.conindid = i.indexrelid)
    LOOP
        RAISE NOTICE 'dropping %', r.idx;
        EXECUTE 'DROP INDEX ' || r.idx;
    END LOOP;
END $$;
DROP MATERIALIZED VIEW IF EXISTS sales_by_month_category;
DROP FUNCTION IF EXISTS count_estimate(text);
ANALYZE;
SELECT pg_stat_statements_reset();
SELECT indexrelid::regclass AS remaining_index FROM pg_index i JOIN pg_class t ON t.oid = i.indrelid
JOIN pg_namespace n ON n.oid = t.relnamespace WHERE n.nspname = 'public' ORDER BY 1;
