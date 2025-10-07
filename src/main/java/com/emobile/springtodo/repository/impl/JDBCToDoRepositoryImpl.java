package com.emobile.springtodo.repository.impl;

import com.emobile.springtodo.entity.ToDo;
import com.emobile.springtodo.exception.DatabaseUnavailableException;
import com.emobile.springtodo.exception.InvalidPaginationParametersException;
import com.emobile.springtodo.exception.ToDoNotFoundException;
import com.emobile.springtodo.mapper.JDBCToDoMapper;
import com.emobile.springtodo.repository.ToDoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class JDBCToDoRepositoryImpl implements ToDoRepository {

    private final JdbcTemplate jdbcTemplate;
    private final JDBCToDoMapper mapper;

    @Override
    public ToDo save(ToDo todo) {
        if (todo.getId() == null) {
            todo.setId(UUID.randomUUID());
        }

        String query = "INSERT INTO todo (id, description, expiration_date, is_done) VALUES (?, ?, ?, ?)";

        try {
            jdbcTemplate.update(query,
                    todo.getId(),
                    todo.getDescription(),
                    todo.getExpirationDate(),
                    todo.isDone());
            return todo;
        } catch (DataAccessException e) {
            throw new DatabaseUnavailableException("Failed to save ToDo", e);
        }
    }

    @Override
    public Optional<ToDo> findById(UUID id) {
        String query = "SELECT * FROM todo WHERE id = ?";
        try {
            ToDo toDo = jdbcTemplate.queryForObject(query, mapper, id);
            return Optional.ofNullable(toDo);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        } catch (DataAccessException e) {
            throw new DatabaseUnavailableException("Failed to access database while fetching ToDo by id " + id, e);
        }
    }

    @Override
    public ToDo update(ToDo todo, UUID id) {
        String sql = "UPDATE todo SET description = ?, expiration_date = ?, is_done = ? WHERE id = ?";

        try {
            int rowsChanged = jdbcTemplate.update(sql,
                    todo.getDescription(),
                    todo.getExpirationDate(),
                    todo.isDone(),
                    id);

            if (rowsChanged == 0) {
                throw new ToDoNotFoundException(id);
            }
            todo.setId(id);
            return todo;
        } catch (DataAccessException e) {
            throw new DatabaseUnavailableException("Failed to update ToDo with id " + id, e);
        }
    }

    @Override
    public void delete(UUID id) {
        String sql = "DELETE FROM todo WHERE id = ?";

        try {
            int rowsChanged = jdbcTemplate.update(sql, id);
            if (rowsChanged == 0) {
                throw new ToDoNotFoundException(id);
            }
        } catch (DataAccessException e) {
            throw new DatabaseUnavailableException("Failed to delete ToDo with id " + id, e);
        }
    }

    @Override
    public List<ToDo> findAll(int limit, int offset) {
        if (limit <= 0 || offset < 0) {
            throw new InvalidPaginationParametersException("Limit must be positive and offset must be non-negative");
        }

        String query = "SELECT * FROM todo ORDER BY id LIMIT ? OFFSET ?";

        try {
            List<ToDo> todos = jdbcTemplate.query(query, mapper, limit, offset);
            return todos;
        } catch (DataAccessException e) {
            throw new DatabaseUnavailableException("Failed to fetch ToDo list from database", e);
        }
    }

    @Override
    public int countByDone(boolean done) {
        String sql = "SELECT COUNT(*) FROM todo WHERE is_done = ?";
        return jdbcTemplate.queryForObject(sql, Integer.class, done);
    }

    @Override
    public int countAll() {
        String sql = "SELECT COUNT(*) FROM todo";
        return jdbcTemplate.queryForObject(sql, Integer.class);
    }

    @Override
    public void deleteAll() {
        String sql = "DELETE FROM todo ";

        try {
            jdbcTemplate.update(sql);
        } catch (DataAccessException e) {
            throw new DatabaseUnavailableException("Failed to delete all ToDos ", e);
        }
    }
}
