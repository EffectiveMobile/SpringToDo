INSERT INTO users (username, password)
VALUES ('testuser', 'password');
INSERT INTO users_roles (user_id, role_id)
VALUES ((SELECT id FROM users WHERE username = 'testuser'),
        (SELECT id FROM roles WHERE name = 'USER'));

INSERT INTO todos (title, description, status)
VALUES ('Test Todo', 'Test Description', 'CREATED');