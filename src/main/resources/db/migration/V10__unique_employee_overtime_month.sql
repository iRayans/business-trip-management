-- V9 restricts overtime_month to the first day of the month.
-- Stop before changing data if old entries need review.
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM overtime_entries
               GROUP BY employee_id, overtime_month HAVING COUNT(*) > 1) THEN
        RAISE EXCEPTION 'Resolve duplicate overtime months before V10'
            USING HINT = 'Run check-duplicates.sql, review entries and retry.';
    END IF;
END $$;

ALTER TABLE overtime_entries ADD CONSTRAINT uk_overtime_employee_month
    UNIQUE (employee_id, overtime_month);
