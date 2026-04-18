-- Create a test organization
INSERT INTO
    organizations (id, name)
VALUES
    (
        '550e8400-e29b-41d4-a716-446655440000',
        'Test Corp'
    );

-- Create an Admin
INSERT INTO
    users (
    id,
    name,
    username,
    password,
    role,
    organization_id,
    status
)
VALUES
    (
        '3a800a99-7606-422a-bd20-e7aa029d1ad5',
        'an_admin',
        'admin_user',
        '{noop}password',
        'ADMIN',
        '550e8400-e29b-41d4-a716-446655440000',
        'ACTIVE'
    );

-- Create a regular Operator
INSERT INTO
    users (
    id,
    name,
    username,
    password,
    role,
    organization_id,
    status
)
VALUES
    (
        '72ce52f1-66da-4c5c-8679-a9e8427cc6da',
        'an_operator',
        'operator_user',
        '{noop}password',
        'OPERATOR',
        '550e8400-e29b-41d4-a716-446655440000',
        'ACTIVE'
    );