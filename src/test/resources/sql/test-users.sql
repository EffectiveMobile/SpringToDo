INSERT INTO users (id, username, password)
VALUES (1, 'admin', '$2a$10$exampleEncodedPassword1'),
       (2, 'user1', '$2a$10$exampleEncodedPassword2');

INSERT INTO users_roles (user_id, role_id) VALUES (1, 1),
    (1, 2), (2, 2);