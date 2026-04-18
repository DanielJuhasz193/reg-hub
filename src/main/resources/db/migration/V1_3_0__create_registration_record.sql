CREATE TABLE registration_records (
  id               UUID      PRIMARY KEY,
  organization_id  UUID      NOT NULL,
  link_id          UUID      NOT NULL,
  registered_at    TIMESTAMP NOT NULL
);

CREATE INDEX idx_registration_records_org ON registration_records (organization_id);
