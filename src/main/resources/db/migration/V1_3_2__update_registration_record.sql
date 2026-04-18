ALTER TABLE registration_records
  ALTER COLUMN registered_at TYPE TIMESTAMP WITH TIME ZONE USING registered_at::TIMESTAMP WITH TIME ZONE;

ALTER TABLE registration_records
  ADD COLUMN name                VARCHAR NOT NULL,
  ADD COLUMN registration_result VARCHAR NOT NULL;
