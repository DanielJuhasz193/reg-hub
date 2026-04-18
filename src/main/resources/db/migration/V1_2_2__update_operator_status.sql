ALTER TABLE users ADD COLUMN status VARCHAR(20);

UPDATE users SET status = CASE WHEN must_change_password THEN 'PENDING' ELSE 'ACTIVE' END;

ALTER TABLE users ALTER COLUMN status SET NOT NULL;

ALTER TABLE users DROP COLUMN must_change_password;
