package com.emobile.springtodo.repository;

import com.emobile.springtodo.entity.Tasks;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class TaskRepository {

    private final JdbcTemplate jdbcTemplate;

    public TaskRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Tasks> taskRowMapper = (rs, rowNum) -> new Tasks(
            rs.getLong("id"),
            rs.getString("title"),
            rs.getString("description"),
            rs.getBoolean("completed"),
            rs.getTimestamp("created_at").toLocalDateTime()
    );

    public int countCompleted() {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM tasks WHERE completed = true", Integer.class);
    }

    public List<Tasks> findAll(int limit, int offset) {
        String sql = "SELECT * FROM tasks ORDER BY created_at DESC LIMIT ? OFFSET ?";
        return jdbcTemplate.query(sql, taskRowMapper, limit, offset);
    }

    public Optional<Tasks> findById(Long id) {
        String sql = "SELECT * FROM tasks WHERE id = ?";
        return jdbcTemplate.query(sql, taskRowMapper, id).stream().findFirst();
    }

    public Long save(Tasks tasks) {
        String sql = "INSERT INTO tasks (title, description, completed, created_at) VALUES (?, ?, ?, ?) RETURNING id";
        return jdbcTemplate.queryForObject(sql, Long.class,
                tasks.getTitle(), tasks.getDescription(), tasks.isCompleted(), tasks.getCreatedAt());
    }

    public int update(Tasks tasks) {
        String sql = "UPDATE tasks SET title = ?, description = ?, completed = ? WHERE id = ?";
        return jdbcTemplate.update(sql, tasks.getTitle(), tasks.getDescription(), tasks.isCompleted(), tasks.getId());
    }

    public int delete(Long id) {
        String sql = "DELETE FROM tasks WHERE id = ?";
        return jdbcTemplate.update(sql, id);
    }
}
