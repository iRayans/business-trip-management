ALTER TABLE employees
    ADD COLUMN employee_type VARCHAR(20) NOT NULL
        CONSTRAINT chk_employee_type
            CHECK (employee_type IN ('CIVILIAN', 'MILITARY'));