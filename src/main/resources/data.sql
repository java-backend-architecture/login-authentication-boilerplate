-- Fixed UUIDs so that account ids are predictable in tests and in demos.
-- {noop} passwords are for the demo only.
INSERT INTO users (username, password, enabled) VALUES
    ('11111111-1111-1111-1111-111111111111', '{noop}123', TRUE),
    ('22222222-2222-2222-2222-222222222222', '{noop}456', TRUE);

INSERT INTO authorities (username, authority) VALUES
    ('11111111-1111-1111-1111-111111111111', 'ROLE_USER'),
    ('22222222-2222-2222-2222-222222222222', 'ROLE_ADMIN');

-- Account 1 has two logins on purpose: signing in with either of them
-- must produce the same account id (and the same "sub" in tokens).
INSERT INTO logins (login, user_id) VALUES
    ('a@gmail.com',     '11111111-1111-1111-1111-111111111111'),
    ('a.alt@gmail.com', '11111111-1111-1111-1111-111111111111'),
    ('b@gmail.com',     '22222222-2222-2222-2222-222222222222');