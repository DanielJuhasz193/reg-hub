CREATE TABLE IF NOT EXISTS links (
    id UUID PRIMARY KEY,
    base_url VARCHAR(255) NOT NULL,
    token TEXT NOT NULL,
    valid_until VARCHAR(255) NOT NULL,
    organization_id UUID NOT NULL
);