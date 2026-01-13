package com.emobile.springtodo.mapper;


import com.emobile.springtodo.enums.Role;
import com.emobile.springtodo.enums.Status;
import com.emobile.springtodo.model.Todo;
import com.emobile.springtodo.model.User;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;


@Component
public class RowMappers {

    public final RowMapper<User> userRowMapper = (rs, rowNum) -> User.builder()
            .id(rs.getLong("id"))
            .username(rs.getString("username"))
            .password(rs.getString("password"))
            .build();

    public final RowMapper<Role> roleRowMapper = (rs, rowNum) ->
            Role.valueOf(rs.getString("role_name"));

    public final RowMapper<Todo> todoRowMapper = (rs, rowNum) -> Todo.builder()
            .id(rs.getLong("id"))
            .title(rs.getString("title"))
            .description(rs.getString("description"))
            .status(Status.valueOf(rs.getString("status")))
            .build();


}
