CREATE TABLE annual_overtime_quotas (
    quota_year integer PRIMARY KEY CHECK (quota_year BETWEEN 1 AND 9999),
    -- NULL is reserved for pre-V11 history awaiting its first HR plan.
    total_seats integer CHECK (total_seats >= 0)
);

CREATE TABLE monthly_overtime_quotas (
    overtime_month date PRIMARY KEY CHECK (EXTRACT(DAY FROM overtime_month) = 1),
    quota_year integer NOT NULL REFERENCES annual_overtime_quotas(quota_year),
    allocated_seats integer NOT NULL CHECK (allocated_seats >= 0),
    CHECK (EXTRACT(YEAR FROM overtime_month) = quota_year)
);

INSERT INTO annual_overtime_quotas (quota_year)
SELECT DISTINCT EXTRACT(YEAR FROM overtime_month)::integer FROM overtime_entries;

INSERT INTO monthly_overtime_quotas (overtime_month, quota_year, allocated_seats)
SELECT DISTINCT overtime_month, EXTRACT(YEAR FROM overtime_month)::integer, 0
FROM overtime_entries;

ALTER TABLE overtime_entries ADD CONSTRAINT fk_overtime_entry_month
    FOREIGN KEY (overtime_month) REFERENCES monthly_overtime_quotas(overtime_month);

CREATE INDEX idx_overtime_entries_month ON overtime_entries(overtime_month);
