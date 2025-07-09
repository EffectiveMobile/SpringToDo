CREATE TABLE IF NOT EXISTS tasks (
    id SERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    completed BOOLEAN DEFAULT FALSE
);

INSERT INTO tasks (id, title, description, completed) VALUES
(1, 'Task from SQL', 'test desc', FALSE);
