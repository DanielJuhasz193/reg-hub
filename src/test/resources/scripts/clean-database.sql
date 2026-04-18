-- Multi-table TRUNCATE handles FK constraints between co-listed tables atomically
TRUNCATE TABLE submissions, invitations, users, organizations;
