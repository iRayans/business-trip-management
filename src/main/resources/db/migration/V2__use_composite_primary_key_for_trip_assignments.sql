ALTER TABLE trip_assignments
DROP CONSTRAINT trip_assignments_pkey,
    DROP CONSTRAINT uk_employee_trip,
    DROP COLUMN id,
    ADD CONSTRAINT trip_assignments_pkey
        PRIMARY KEY (employee_id, business_trip_id);