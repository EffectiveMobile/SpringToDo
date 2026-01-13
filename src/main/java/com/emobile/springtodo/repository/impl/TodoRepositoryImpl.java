package com.emobile.springtodo.repository.impl;

import com.emobile.springtodo.dto.TodoCreateDto;
import com.emobile.springtodo.enums.Status;
import com.emobile.springtodo.mapper.RowMappers;
import com.emobile.springtodo.model.Todo;
import com.emobile.springtodo.repository.TodoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static com.emobile.springtodo.enums.Status.CREATED;


@RequiredArgsConstructor
@Repository
public class TodoRepositoryImpl implements TodoRepository {
    private final JdbcTemplate jdbcTemplate;
    private final RowMappers mapper;

    @Override
    public List<Todo> findAll(int limit, int offset) {
        String sql = """
                SELECT * FROM todos
                ORDER BY id
                LIMIT ? OFFSET ?
                """;

        return jdbcTemplate.query(sql, mapper.todoRowMapper, limit, offset);
    }

    @Override
    public Optional<Todo> create(TodoCreateDto dto) {
        String sql = "INSERT INTO todos (title, description,status) VALUES (?,?,?) RETURNING *";

        return jdbcTemplate.query(sql, mapper.todoRowMapper, dto.getTitle(), dto.getDescription(), CREATED.toString())
                .stream()
                .findFirst();
    }

    @Override
    public void addTodoToUser(String todoTitle, String userName) {
        String sql = """
                INSERT INTO users_todos (user_id, todo_id)
                VALUES (
                    (SELECT id FROM users WHERE username = ?),
                    (SELECT id FROM todos WHERE title = ?)
                )
                """;

        jdbcTemplate.update(sql, userName, todoTitle);
    }

    @Override
    public List<Todo> findTodosByUserName(String userName, int limit, int offset) {
        String sql = """   
                SELECT t.*
                FROM todos t
                JOIN users_todos ut ON t.id = ut.todo_id
                WHERE ut.user_id = (SELECT id FROM users WHERE username = ?)
                ORDER BY t.id
                LIMIT ? OFFSET ?
                """;

        return jdbcTemplate.query(sql, mapper.todoRowMapper, userName, limit, offset);
    }

    @Override
    public int deleteTodoFromUserByUsername(String username, String todoTitle) {
        String sql = """
                DELETE FROM users_todos
                WHERE user_id = (SELECT id FROM users WHERE username = ?)
                  AND todo_id = (SELECT id FROM todos WHERE title = ?)
                """;

        return jdbcTemplate.update(sql, username, todoTitle);
    }

    @Override
    @Transactional
    public int updateStatus(String username, Status status, String todoTitle) {
        String sql = """
                UPDATE todos
                SET status = ?
                WHERE id = (
                    SELECT t.id
                    FROM todos t
                    JOIN users_todos ut ON t.id = ut.todo_id
                    JOIN users u ON u.id = ut.user_id
                    WHERE u.username = ?
                      AND t.title = ?
                    LIMIT 1
                )
                """;

        return jdbcTemplate.update(sql, status.toString(), username, todoTitle);
    }

    @Override
    public int countAllTodos() {
        String sql = "SELECT COUNT(todos) FROM todos";
        return jdbcTemplate.queryForObject(sql, Integer.class);
    }

    @Override
    public int countTodosByUserName(String userName) {
        String sql = "SELECT COUNT(*) FROM users_todos ut " +
                "JOIN users u ON ut.user_id = u.id " +
                "WHERE u.username = ?";
        return jdbcTemplate.queryForObject(sql, Integer.class, userName);
    }

    @Override
    public void deleteTodoById(Long id) {
        String sql = "DELETE FROM todos WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }

}
