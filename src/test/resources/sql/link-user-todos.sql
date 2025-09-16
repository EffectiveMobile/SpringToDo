INSERT INTO users_todos (user_id, todo_id) VALUES
    ((SELECT id FROM users WHERE username = 'testuser'),
     (SELECT id FROM todos WHERE title = 'Test Todo'));
