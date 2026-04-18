ALTER TABLE users
    ADD CONSTRAINT fk_users_organization
        FOREIGN KEY (organization_id) REFERENCES organizations (id);

ALTER TABLE invitations
    ADD CONSTRAINT fk_invitations_organization
        FOREIGN KEY (organization_id) REFERENCES organizations (id);

ALTER TABLE submissions
    ADD CONSTRAINT fk_submissions_organization
        FOREIGN KEY (organization_id) REFERENCES organizations (id);

ALTER TABLE submissions
    ADD CONSTRAINT fk_submissions_invitation
        FOREIGN KEY (invitation_id) REFERENCES invitations (id);
