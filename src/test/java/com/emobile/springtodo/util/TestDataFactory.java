package com.emobile.springtodo.util;

import com.emobile.springtodo.dto.request.ToDoRequestDto;
import com.emobile.springtodo.dto.response.ToDoResponseDto;
import com.emobile.springtodo.entity.ToDo;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class TestDataFactory {

    public static ToDo createToDo(String id, String description, LocalDateTime expirationDate, boolean done) {
        return ToDo.builder()
                .id(UUID.fromString(id))
                .description(description)
                .expirationDate(expirationDate)
                .done(done)
                .build();
    }

    public static ToDoRequestDto createRequestDto(String description, LocalDateTime expirationDate, boolean done) {
        return ToDoRequestDto.builder()
                .description(description)
                .expirationDate(expirationDate)
                .done(done)
                .build();
    }

    public static ToDoResponseDto createResponseDto(ToDo entity) {
        return ToDoResponseDto.builder()
                .id(entity.getId())
                .description(entity.getDescription())
                .expirationDate(entity.getExpirationDate())
                .done(entity.isDone())
                .build();
    }

    public static ResultSet mockResultSet(String id, String description, LocalDateTime date, boolean done) throws SQLException {
        ResultSet rs = mock(ResultSet.class);
        when(rs.getString("id")).thenReturn(id);
        when(rs.getString("description")).thenReturn(description);
        when(rs.getObject("expiration_date", LocalDateTime.class)).thenReturn(date);
        when(rs.getBoolean("is_done")).thenReturn(done);
        return rs;
    }
}
