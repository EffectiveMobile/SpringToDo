package com.emobile.springtodo.mapper;

import com.emobile.springtodo.model.Todo;
import com.emobile.springtodo.model.TodoPriority;
import com.emobile.springtodo.model.TodoStatus;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class TodoMapper implements RowMapper<Todo> {
    @Override
    public Todo mapRow(ResultSet rs, int rowNum) throws SQLException {
        Todo toDo = new Todo();
        toDo.setId(rs.getLong("id"));
        toDo.setToDoTitle((rs.getString("todo_title")));
        toDo.setDescription(rs.getString("description"));
        toDo.setToDoPriority(TodoPriority.valueOf(rs.getString("todo_priority")));
        toDo.setToDoStatus(TodoStatus.valueOf(rs.getString("todo_status")));
        return toDo;
    }


}