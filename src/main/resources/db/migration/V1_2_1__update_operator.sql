ALTER TABLE users
    ADD COLUMN username VARCHAR(50) UNIQUE NOT NULL,
    ADD COLUMN password VARCHAR(255) NOT NULL,
    ADD COLUMN must_change_password BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN role VARCHAR(20) NOT NULL;

CREATE UNIQUE INDEX idx_users_org_username ON users(organization_id, username);

CREATE INDEX idx_users_org ON users(organization_id);