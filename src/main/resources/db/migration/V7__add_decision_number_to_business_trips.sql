ALTER TABLE business_trips
    ADD COLUMN decision_number VARCHAR(50) NOT NULL UNIQUE
        CHECK (decision_number ~ '^[0-9]+$');
