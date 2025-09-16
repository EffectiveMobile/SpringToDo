DELETE FROM users_todos;
DELETE FROM users_roles;
DELETE FROM todos;
DELETE FROM users;
DELETE FROM roles;
ALTER SEQUENCE users_id_seq RESTART WITH 1;