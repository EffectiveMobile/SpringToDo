DROP TABLE IF EXISTS task;

CREATE TABLE IF NOT EXISTS task (
     id BIGSERIAL PRIMARY KEY,
     title VARCHAR(255) NOT NULL,
     description TEXT,
     completed BOOLEAN DEFAULT FALSE,
     created_at TIMESTAMP DEFAULT now()
);