CREATE TABLE overtime_entries (
    id UUID PRIMARY KEY,
    employee_id UUID NOT NULL REFERENCES employees(id),
    overtime_month DATE NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT chk_overtime_first_day CHECK (EXTRACT(DAY FROM overtime_month) = 1)
);

-- Multiple records in one month for the same employee are valid.
CREATE INDEX idx_overtime_employee_month ON overtime_entries(employee_id, overtime_month);
CREATE INDEX idx_overtime_month ON overtime_entries(overtime_month DESC, created_at DESC);
