package com.emobile.springtodo.repository;

import com.emobile.springtodo.exception.TodoException;
import com.emobile.springtodo.mapper.TodoMapper;
import com.emobile.springtodo.model.Todo;
import com.emobile.springtodo.model.TodoStatus;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Repository
public class JdbcTodoRepository implements TodoRepository {

    private final JdbcTemplate jdbcTemplate;

    private final AtomicInteger todoServiceCounter;

    public JdbcTodoRepository(JdbcTemplate jdbcTemplate, MeterRegistry registry) {
        this.jdbcTemplate = jdbcTemplate;
        todoServiceCounter = new AtomicInteger(0);
        Gauge.builder("Completed tasks", todoServiceCounter::get).register(registry);
    }

    @Override
    public void saveToDo(Todo toDo) {
        if (toDo.getToDoTitle() == null || toDo.getDescription() == null || toDo.getToDoPriority() == null) {
            throw new TodoException("Please make sure description,title,priority are not empty");
        }

        if (toDo.getToDoStatus() != null && toDo.getToDoStatus() == TodoStatus.IN_PROGRESS || toDo.getToDoStatus() == TodoStatus.COMPLETED) {
            throw new TodoException("You are not allowed to set status to 'COMPLETED' or 'IN_PROGRESS'. These parameters are set by the performer using 'updateToDoById' function to inform the admin about his/her progress and 'PENDING' is set by default");
        }
        toDo.setToDoStatus(TodoStatus.PENDING);

        jdbcTemplate.update("INSERT INTO todo (todo_title,description,todo_priority,todo_status) VALUES(?,?,?,?)",
                toDo.getToDoTitle(),
                toDo.getDescription(),
                toDo.getToDoPriority().name(),
                toDo.getToDoStatus().name());
    }


    @Override
    public void updateToDoById(Todo toDo, Long toDoId) {
        try {

            String newStatus = toDo.getToDoStatus().name();
            String currentStatus = getStatusByIdQuery(toDoId);

            int updatedRows = jdbcTemplate.update("UPDATE todo SET todo_status = ?::todo_status_enum WHERE id = ?", newStatus, toDoId);


            if (updatedRows > 0 && "COMPLETED".equals(currentStatus) && !"COMPLETED".equals(newStatus)) {

                todoServiceCounter.decrementAndGet();

            } else if (updatedRows > 0 && !"COMPLETED".equals(currentStatus) && "COMPLETED".equals(newStatus)) {

                todoServiceCounter.incrementAndGet();
            }

            if ("PENDING".equals(newStatus)) {
                throw new TodoException("If todo is incomplete you can set status to IN_PROGRESS");
            }

            if (newStatus.equals(currentStatus)) {
                throw new TodoException("Status already set to " + newStatus);
            }


        } catch (DataAccessException e) {
            throw new TodoException("Todo for id " + toDoId + " is not found");
        }

    }

    private String getStatusByIdQuery(Long toDoId) {
        return jdbcTemplate.queryForObject("SELECT todo_status FROM todo WHERE id = ?", String.class, toDoId);
    }

    @Override
    public List<Todo> findAllToDo() {
        List<Todo> toDoList = jdbcTemplate.query("SELECT * FROM todo", new TodoMapper());
        if (toDoList.isEmpty()) {
            throw new TodoException("No todos found");
        }
        return toDoList;
    }

    @Override
    public Page<Todo> findAllToDoByFilter(Todo todo, Pageable pageable) {

           int total = jdbcTemplate.queryForObject(

                   "SELECT count(1) AS row_count FROM todo WHERE  " + "todo_status = ?::todo_status_enum OR todo_priority = ?::todo_priority_enum",

                   Integer.class,

                   todo.getToDoStatus() != null ? todo.getToDoStatus().name() : null,

                   todo.getToDoPriority() != null ? todo.getToDoPriority().name() : null);

           List<Todo> toDoList = jdbcTemplate.query("SELECT * FROM todo WHERE " + "todo_status = ?::todo_status_enum OR todo_priority = ?::todo_priority_enum" + " LIMIT ? OFFSET ?", new TodoMapper(), todo.getToDoStatus() != null ? todo.getToDoStatus().name() : null, todo.getToDoPriority() != null ? todo.getToDoPriority().name() : null, pageable.getPageSize(), pageable.getOffset());

           return new PageImpl<>(toDoList, pageable, total);
    }

    @Override
    public void deleteById(Long id) {
        try {

            String status = getStatusByIdQuery(id);
            int result = jdbcTemplate.update("DELETE FROM todo WHERE id=?", id);

            if (result > 0 && "COMPLETED".equals(status)) {
                todoServiceCounter.decrementAndGet();
            }
        } catch (DataAccessException e) {
            throw new TodoException("todo by id " + id + " doesn't exist or has been deleted");
        }
    }


    @Override
    public void deleteAllToDo() {

        jdbcTemplate.update("TRUNCATE todo");

        todoServiceCounter.getAndSet(0);

    }


}