package com.emobile.springtodo.mapper;

import com.emobile.springtodo.entity.ToDo;

import static com.emobile.springtodo.util.TestDataFactory.mockResultSet;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JDBCToDoMapperTest {

    private static final String FIXED_ID = "00000000-0000-0000-0000-000000000001";
    private static final String FIXED_DESCRIPTION = "Test description";
    private static final LocalDateTime FIXED_DATE = LocalDateTime.of(2026, 1, 1, 12, 0);

    private JDBCToDoMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new JDBCToDoMapper();
    }

    @Test
    @DisplayName("mapRow() should map ResultSet to ToDo entity correctly")
    void mapRow_shouldMapResultSetToToDo() throws SQLException {
        ResultSet rs = mockResultSet(FIXED_ID, FIXED_DESCRIPTION, FIXED_DATE, true);

        ToDo actualEntity = mapper.mapRow(rs, 1);

        assertEquals(UUID.fromString(FIXED_ID), actualEntity.getId());
        assertEquals(FIXED_DESCRIPTION, actualEntity.getDescription());
        assertEquals(FIXED_DATE, actualEntity.getExpirationDate());
        assertTrue(actualEntity.isDone());
    }

    @Test
    @DisplayName("mapRow() should handle is_done = false")
    void mapRow_shouldHandleFalseFlag() throws SQLException {
        ResultSet rs = mockResultSet(FIXED_ID, FIXED_DESCRIPTION, FIXED_DATE, false);

        ToDo actualEntity = mapper.mapRow(rs, 1);

        assertFalse(actualEntity.isDone());
    }

    @Test
    @DisplayName("mapRow() should handle null expiration_date")
    void mapRow_shouldHandleNullExpirationDate() throws SQLException {
        ResultSet rs = mock(ResultSet.class);
        when(rs.getString("id")).thenReturn(FIXED_ID);
        when(rs.getString("description")).thenReturn(FIXED_DESCRIPTION);
        when(rs.getObject("expiration_date", LocalDateTime.class)).thenReturn(null);
        when(rs.getBoolean("is_done")).thenReturn(true);

        ToDo actualEntity = mapper.mapRow(rs, 1);

        assertNull(actualEntity.getExpirationDate());
    }

    @Test
    @DisplayName("mapRow() should propagate SQLException")
    void mapRow_shouldPropagateSQLException() throws SQLException {
        ResultSet rs = mock(ResultSet.class);
        when(rs.getString("id")).thenThrow(new SQLException("DB error"));

        assertThrows(SQLException.class, () -> mapper.mapRow(rs, 1));
    }
}
