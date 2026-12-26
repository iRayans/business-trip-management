CREATE TABLE employee_leaves
(
    id            UUID PRIMARY KEY,
    employee_id   UUID        NOT NULL,
    leave_type    VARCHAR(20) NOT NULL,
    location_type VARCHAR(20) NOT NULL,
    start_date    DATE        NOT NULL,
    end_date      DATE        NOT NULL,
    created_at    TIMESTAMPTZ NOT NULL,
    updated_at    TIMESTAMPTZ NOT NULL,

    CONSTRAINT chk_leave_dates
        CHECK (end_date >= start_date),

    CONSTRAINT fk_leave_employee
        FOREIGN KEY (employee_id)
            REFERENCES employees (id),

    CHECK (leave_type IN ('CASUAL', 'REGULAR', 'SICK', 'ORDINARY')),
    CHECK (location_type IN ('DOMESTIC', 'INTERNATIONAL'))
);