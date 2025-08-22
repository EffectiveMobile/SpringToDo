package com.emobile.springtodo.repository;

import com.emobile.springtodo.entity.Task;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class TaskRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Task> taskRowMapper = (rs, rowNum) -> new Task(
            rs.getLong("id"),
            rs.getString("title"),
            rs.getString("description"),
            rs.getBoolean("completed"),
            rs.getTimestamp("created_at").toLocalDateTime()
    );

    public Optional<Task> findById(Long id) {
        String sql = "SELECT * FROM task WHERE id = ?";
        return jdbcTemplate.query(sql, taskRowMapper, id).stream()
                .findFirst();
    }

    public List<Task> findAll(int limit, int offset) {
        String sql = "SELECT * FROM task ORDER BY created_at DESC LIMIT ?, ? ";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Task.class), limit, offset);
    }

    public Long save(Task task) {
        String sql = "INSERT INTO task (title, description, completed) VALUES (?, ?, ?) RETURNING id";
        return jdbcTemplate.queryForObject(sql, Long.class,
                task.getTitle(), task.getDescription(), task.isCompleted());
    }

    public int update(Task task) {
        String sql = "UPDATE task Set title = ?, description = ?, completed = ? WHERE id = ?";
        return jdbcTemplate.update(sql, task.getTitle(), task.getDescription(), task.isCompleted(), task.getId());
    }

    public int delete(Long id) {
        String sql = "DELETE FROM task WHERE id = ?";
        return jdbcTemplate.update(sql, id);
    }

    public int completedCountAllTasks() {
        String sql = "SELECT COUNT(*) FROM task WHERE completed = true";
        return jdbcTemplate.queryForObject(sql, Integer.class);
    }

}
