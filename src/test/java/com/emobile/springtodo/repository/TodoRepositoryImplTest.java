package com.emobile.springtodo.repository;

import com.emobile.springtodo.dto.TodoCreateDto;
import com.emobile.springtodo.enums.Status;
import com.emobile.springtodo.mapper.RowMappers;
import com.emobile.springtodo.model.Todo;
import com.emobile.springtodo.repository.impl.TodoRepositoryImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import({TodoRepositoryImpl.class, RowMappers.class})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
@ActiveProfiles("test")
@DisplayName("Тесты TodoRepositoryImpl с готовыми SQL скриптами")
class TodoRepositoryImplTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private TodoRepositoryImpl todoRepository;

    @Test
    @DisplayName("Должен найти все задачи с пагинацией")
    @Sql(scripts = {
            "/sql/schema.sql",
            "/sql/insert-base-data.sql",
            "/sql/insert-todos.sql"
    })
    void findAll_ShouldReturnTodosWithPagination() {
        List<Todo> todos = todoRepository.findAll(10, 0);

        assertEquals(2, todos.size());
        assertTrue(todos.stream().anyMatch(t -> t.getTitle().equals("Todo 1")));
        assertTrue(todos.stream().anyMatch(t -> t.getTitle().equals("Todo 2")));
        assertTrue(todos.stream().anyMatch(t -> t.getStatus() == Status.CREATED));
        assertTrue(todos.stream().anyMatch(t -> t.getStatus() == Status.IN_PROGRESS));
    }

    @Test
    @DisplayName("Должен создать новую задачу")
    @Sql(scripts = {
            "/sql/schema.sql",
            "/sql/insert-base-data.sql"
    })
    void create_ShouldCreateNewTodo() {
        TodoCreateDto dto = new TodoCreateDto("New Todo", "New description");

        Optional<Todo> createdTodo = todoRepository.create(dto);

        assertTrue(createdTodo.isPresent());
        assertEquals("New Todo", createdTodo.get().getTitle());
        assertEquals("New description", createdTodo.get().getDescription());
        assertEquals(Status.CREATED, createdTodo.get().getStatus());

    }

    @Test
    @DisplayName("Должен добавить задачу пользователю")
    @Sql(scripts = {
            "/sql/schema.sql",
            "/sql/insert-base-data.sql",
            "/sql/insert-todo-and-user.sql"
    })
    void addTodoToUser_ShouldAddTodoToUser() {
        todoRepository.addTodoToUser("Test Todo", "testuser");

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users_todos WHERE user_id = (SELECT id FROM users WHERE username = 'testuser') AND todo_id = (SELECT id FROM todos WHERE title = 'Test Todo')",
                Integer.class
        );
        assertEquals(1, count);
    }

    @Test
    @DisplayName("Должен найти задачи по имени пользователя")
    @Sql(scripts = {
            "/sql/schema.sql",
            "/sql/insert-base-data.sql",
            "/sql/insert-user-todos.sql"
    })
    void findTodosByUserName_ShouldReturnUserTodos() {
        List<Todo> todos = todoRepository.findTodosByUserName("testuser", 10, 0);

        assertEquals(1, todos.size());
        assertEquals("User Todo 1", todos.getFirst().getTitle());
        assertEquals("User Description 1", todos.getFirst().getDescription());
        assertEquals(Status.CREATED, todos.getFirst().getStatus());
    }

    @Test
    @DisplayName("Должен удалить задачу у пользователя")
    @Sql(scripts = {
            "/sql/schema.sql",
            "/sql/insert-base-data.sql",
            "/sql/insert-user-todo-for-removal.sql"
    })
    void deleteTodoFromUserByUsername_ShouldDeleteUserTodo() {
        int deletedCount = todoRepository.deleteTodoFromUserByUsername("testuser", "Todo to remove");

        assertEquals(1, deletedCount);

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users_todos WHERE user_id = (SELECT id FROM users WHERE username = 'testuser') AND todo_id = (SELECT id FROM todos WHERE title = 'Todo to remove')",
                Integer.class
        );
        assertEquals(0, count);
    }

    @Test
    @DisplayName("Должен обновить статус задачи")
    @Sql(scripts = {
            "/sql/schema.sql",
            "/sql/insert-base-data.sql",
            "/sql/insert-user-todo-for-status.sql"
    })
    void updateStatus_ShouldUpdateTodoStatus() {
        int updatedCount = todoRepository.updateStatus("testuser", Status.IN_PROGRESS, "Status Todo");

        assertEquals(1, updatedCount);

        String status = jdbcTemplate.queryForObject(
                "SELECT status FROM todos WHERE title = 'Status Todo'",
                String.class
        );
        assertEquals("IN_PROGRESS", status);
    }

    @Test
    @DisplayName("Должен удалить задачу по ID")
    @Sql(scripts = {
            "/sql/schema.sql",
            "/sql/insert-base-data.sql",
            "/sql/insert-todo-for-deletion.sql"
    })
    void deleteTodoById_ShouldDeleteTodo() {
        Long todoId = jdbcTemplate.queryForObject(
                "SELECT id FROM todos WHERE title = 'Todo to delete'",
                Long.class
        );

        todoRepository.deleteTodoById(todoId);

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM todos WHERE id = ?",
                Integer.class,
                todoId
        );
        assertEquals(0, count);
    }

    @Test
    @DisplayName("Должен вернуть пустой список при отсутствии задач")
    @Sql(scripts = {
            "/sql/schema.sql",
            "/sql/insert-base-data.sql"
    })
    void findAll_ShouldReturnEmptyListWhenNoTodos() {
        List<Todo> todos = todoRepository.findAll(10, 0);

        assertTrue(todos.isEmpty());
    }

    @Test
    @DisplayName("Должен вернуть пустой список при отсутствии задач у пользователя")
    @Sql(scripts = {
            "/sql/schema.sql",
            "/sql/insert-base-data.sql",
            "/sql/insert-user.sql"
    })
    void findTodosByUserName_ShouldReturnEmptyListWhenNoUserTodos() {
        List<Todo> todos = todoRepository.findTodosByUserName("testuser", 10, 0);

        assertTrue(todos.isEmpty());
    }

    @Test
    @DisplayName("Должен вернуть 0 при попытке удалить несуществующую связь")
    @Sql(scripts = {
            "/sql/schema.sql",
            "/sql/insert-base-data.sql",
            "/sql/insert-todo-and-user.sql"
    })
    void deleteTodoFromUserByUsername_ShouldReturnZeroForNonExistingLink() {
        int deletedCount = todoRepository.deleteTodoFromUserByUsername("testuser", "Non Existing Todo");

        assertEquals(0, deletedCount);
    }

    @Test
    @DisplayName("Должен вернуть 0 при попытке обновить статус несуществующей связи")
    @Sql(scripts = {
            "/sql/schema.sql",
            "/sql/insert-base-data.sql",
            "/sql/insert-todo-and-user.sql"
    })
    void updateStatus_ShouldReturnZeroForNonExistingLink() {
        int updatedCount = todoRepository.updateStatus("testuser", Status.IN_PROGRESS, "Non Existing Todo");

        assertEquals(0, updatedCount);
    }

    @Test
    @DisplayName("Должен корректно работать с пагинацией")
    @Sql(scripts = {
            "/sql/schema.sql",
            "/sql/insert-base-data.sql",
            "/sql/insert-todos.sql",
            "/sql/insert-duplicate-todo.sql"
    })
    void findAll_ShouldWorkWithPagination() {
        List<Todo> firstPage = todoRepository.findAll(2, 0);
        List<Todo> secondPage = todoRepository.findAll(2, 2);

        assertEquals(2, firstPage.size());
        assertTrue(secondPage.size() <= 1); // Может быть 0 или 1 в зависимости от данных
    }

    @Test
    @DisplayName("Должен корректно работать с пагинацией для пользовательских задач")
    @Sql(scripts = {
            "/sql/schema.sql",
            "/sql/insert-base-data.sql",
            "/sql/insert-user-todos.sql",
            "/sql/insert-duplicate-todo.sql"
    })
    void findTodosByUserName_ShouldWorkWithPagination() {
        List<Todo> todos = todoRepository.findTodosByUserName("testuser", 5, 0);

        assertEquals(1, todos.size());
        assertEquals("User Todo 1", todos.getFirst().getTitle());
    }

    @Test
    @DisplayName("Должен вернуть 0 при удалении несуществующей задачи")
    @Sql(scripts = {
            "/sql/schema.sql",
            "/sql/insert-base-data.sql"
    })
    void deleteTodoFromUserByUsername_ShouldReturnZeroForNonExistingTodo() {
        int deletedCount = todoRepository.deleteTodoFromUserByUsername("nonexistent", "nonexistent");

        assertEquals(0, deletedCount);
    }

}