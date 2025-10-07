package com.emobile.springtodo.repository;

import com.emobile.springtodo.entity.ToDo;
import com.emobile.springtodo.exception.ToDoNotFoundException;
import com.emobile.springtodo.mapper.JDBCToDoMapper;
import com.emobile.springtodo.repository.impl.JDBCToDoRepositoryImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.jdbc.DataJdbcTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.jdbc.Sql;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static com.emobile.springtodo.util.TestDataFactory.*;


//@DataJpaTest replace with @DataJdbcTest as our repo configure with jdbs language (not jpa spring repo)
@DataJdbcTest
@Import({JDBCToDoRepositoryImpl.class, JDBCToDoMapper.class})  // import our custom bean and its dependencies for creation
@Testcontainers
@DisplayName("Integration tests for ToDoRepository")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ToDoRepositoryIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgresContainer = new PostgreSQLContainer<>("postgres:15")
            .withDatabaseName("testdb")
            .withUsername("testname")
            .withPassword("testpass");

    @Autowired
    private JDBCToDoRepositoryImpl repository;


    @Test
    @Sql("/test-data/todos.sql")
    @DisplayName("Should find ToDo by ID (happy path)")
    void testFindByIdHappyPath() {
        UUID id = UUID.fromString("1fcc470d-a691-4d0d-9a23-b8b455c5f586");
        Optional<ToDo> todo = repository.findById(id);

        assertTrue(todo.isPresent());
        assertEquals("test task1", todo.get().getDescription());
        assertFalse(todo.get().isDone());
    }

    @Test
    @DisplayName("Should return empty Optional when ToDo not found")
    void testFindByIdNotFound() {
        UUID fake_id = UUID.fromString("1fcc470d-a691-4d0d-9a23-b8b455c5f580");
        Optional<ToDo> todo = repository.findById(fake_id);
        assertTrue(todo.isEmpty());
    }

    @Test
    @DisplayName("Should save a new ToDo")
    void testSaveNewTodo() {
        LocalDateTime FIXED_DATE = LocalDateTime.of(2026, 1, 1, 12, 0);

        ToDo entity = ToDo.builder()
                .id(null)
                .description("New Task")
                .expirationDate(FIXED_DATE)
                .done(false)
                .build();

        ToDo savedEntity = repository.save(entity);
        assertNotNull(savedEntity.getId());
        assertEquals("New Task", savedEntity.getDescription());
    }

    @Test
    @Sql("/test-data/todos.sql")
    @DisplayName("Should update existing ToDo")
    void testUpdateHappyPath() {
        UUID id = UUID.fromString("1fcc470d-a691-4d0d-9a23-b8b455c5f586");
        LocalDateTime NEW_DATE = LocalDateTime.of(2026, 1, 1, 12, 0);
        ToDo updated = createToDo(String.valueOf(id), "Updated Task", NEW_DATE, false);

        ToDo result = repository.update(updated, id);
        assertEquals(id, result.getId());
        assertEquals("Updated Task", result.getDescription());
    }

    @Test
    @DisplayName("Should throw ToDoNotFoundException when updating non-existent ToDo")
    void testUpdateNotFound() {
        UUID fake_id = UUID.fromString("1fcc470d-a691-4d0d-9a23-b8b455c5f580");
        LocalDateTime NEW_DATE = LocalDateTime.of(2026, 1, 1, 12, 0);
        ToDo updated = createToDo(String.valueOf(fake_id), "Updated Task", NEW_DATE, false);


        assertThrows(ToDoNotFoundException.class, () -> repository.update(updated, fake_id));
    }

    @Test
    @Sql("/test-data/todos.sql")
    @DisplayName("Should delete existing ToDo")
    void testDeleteHappyPath() {
        UUID id = UUID.fromString("1fcc470d-a691-4d0d-9a23-b8b455c5f586");
        assertDoesNotThrow(() -> repository.delete(id));

        Optional<ToDo> todo = repository.findById(id);
        assertTrue(todo.isEmpty());
    }

    @Test
    @DisplayName("Should throw ToDoNotFoundException when deleting non-existent ToDo")
    void testDeleteNotFound() {
        UUID fake_id = UUID.fromString("1fcc470d-a691-4d0d-9a23-b8b455c5f580");
        assertThrows(ToDoNotFoundException.class, () -> repository.delete(fake_id));
    }

    @Test
    @Sql("/test-data/todos.sql")
    @DisplayName("Should return all ToDos paginated")
    void testFindAll() {
        List<ToDo> todos = repository.findAll(5, 1);
        assertEquals(5, todos.size());
    }

    @Test
    @Sql("/test-data/todos.sql")
    @DisplayName("Should count todos by done status")
    void testCountByDone() {
        int doneCount = repository.countByDone(true);
        int notDoneCount = repository.countByDone(false);

        assertEquals(4, doneCount);      // depends on todos.sql
        assertEquals(5, notDoneCount);   // depends on в todos.sql
    }

    @Test
    @Sql("/test-data/todos.sql")
    @DisplayName("Should count all todos")
    void testCountAll() {
        int total = repository.countAll();
        assertEquals(9, total); // depends on todos.sql
    }
}
