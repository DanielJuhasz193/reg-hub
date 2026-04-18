ALTER TABLE registration_records RENAME TO submissions;

ALTER TABLE submissions RENAME COLUMN link_id TO invitation_id;
