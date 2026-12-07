CREATE TABLE employees
(
    id              UUID PRIMARY KEY,
    employee_number VARCHAR(50)  NOT NULL UNIQUE,
    first_name      VARCHAR(100) NOT NULL,
    last_name       VARCHAR(100) NOT NULL,
    phone_number    VARCHAR(20)  NOT NULL,
    is_active       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ  NOT NULL,
    updated_at      TIMESTAMPTZ  NOT NULL
);

CREATE TABLE business_trips
(
    id          UUID PRIMARY KEY,
    name        VARCHAR(50)  NOT NULL,
    destination VARCHAR(255) NOT NULL,
    type        VARCHAR(20)  NOT NULL,
    status      VARCHAR(20)  NOT NULL DEFAULT 'SCHEDULED',
    purpose     TEXT         NOT NULL,
    start_date  DATE         NOT NULL,
    end_date    DATE         NOT NULL,
    created_at  TIMESTAMPTZ  NOT NULL,
    updated_at  TIMESTAMPTZ  NOT NULL,

    CONSTRAINT chk_trip_dates
        CHECK (end_date >= start_date),

    CONSTRAINT chk_trip_type
        CHECK (type IN ('DOMESTIC', 'INTERNATIONAL')),

    CONSTRAINT chk_trip_status
        CHECK (status IN ('SCHEDULED', 'IN_PROGRESS',
                          'COMPLETED', 'CANCELLED'))
);

CREATE TABLE trip_assignments
(
    id               UUID PRIMARY KEY,
    employee_id      UUID        NOT NULL,
    business_trip_id UUID        NOT NULL,
    created_at       TIMESTAMPTZ NOT NULL,
    updated_at       TIMESTAMPTZ NOT NULL,

    CONSTRAINT fk_assignment_employee
        FOREIGN KEY (employee_id)
            REFERENCES employees (id),

    CONSTRAINT fk_assignment_trip
        FOREIGN KEY (business_trip_id)
            REFERENCES business_trips (id),

    CONSTRAINT uk_employee_trip
        UNIQUE (employee_id, business_trip_id)
);