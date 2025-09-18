package com.emobile.springtodo.repository;

import com.emobile.springtodo.entity.Task;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@SpringBootTest
@Testcontainers
@DisplayName("Тест репозитория")
public class TaskRepositoryHibernateTest {

    @Autowired
    private TaskRepositoryHibernate repository;

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16")
            .withDatabaseName("postgresTest")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configure(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Test
    @DisplayName("Получение задачи по id")
    @Sql(scripts = "/sql/create-table-task.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = "/sql/delete-table-task.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void finByIdTest() {
        Long id = 1L;

        Task task = repository.findById(id).get();

        assertEquals(id, task.getId());
        assertEquals("title", task.getTitle());
        assertEquals("description", task.getDescription());
        assertFalse(task.isCompleted());
    }

    @Test
    @DisplayName("Получение всех задач с пагинацией")
    @Sql(scripts = "/sql/create-table-task.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = "/sql/delete-table-task.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void findAllTaskTest() {
        int limit = 2;
        int offset = 0;

        List<Task> all = repository.findAll(limit, offset);

        Task task = all.get(0);

        assertEquals(1, all.size());
        assertEquals("title", task.getTitle());
        assertEquals("description", task.getDescription());
        assertFalse(task.isCompleted());

    }

    @Test
    @DisplayName("Сохранение задачи в бд")
    @Sql(scripts = "/sql/create-table-task.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = "/sql/delete-table-task.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void saveTaskTest() {
        Task task = Task.builder()
                .title("title").description("description").completed(false).build();

        Task saved = repository.save(task);
        task.setId(1L);

        assertEquals(saved.getId(), task.getId());
        assertEquals(task.getTitle(), saved.getTitle());
        assertEquals(task.getDescription(), saved.getDescription());
        assertFalse(saved.isCompleted());
    }

    @Test
    @DisplayName("Обновление задачи")
    @Sql(scripts = "/sql/create-table-task.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = "/sql/delete-table-task.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void updateTaskTest() {
        Task task = Task.builder()
                .id(1L).title("newTitle").description("newDescription").completed(true).build();

        Task update = repository.update(task);
        Task beforeUpdate = repository.findById(1L).get();

        assertEquals(1, update);
        assertEquals(task.getId(), beforeUpdate.getId());
        assertEquals(task.getTitle(), beforeUpdate.getTitle());
        assertEquals(task.getDescription(), beforeUpdate.getDescription());
        assertTrue(beforeUpdate.isCompleted());
    }

    @Test
    @DisplayName("Удаление задачи")
    @Sql(scripts = "/sql/create-table-task.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = "/sql/delete-table-task.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void deleteTaskTest() {
        Long taskId = 1L;

        repository.delete(taskId);

        verify(repository, times(1)).delete(taskId);
    }
//    @Test
//    @DisplayName("Получение задачи по id")
//    @Sql(scripts = "/sql/create-table-task.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
//    @Sql(scripts = "/sql/delete-table-task.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
//    void finByIdTest() {
//        Long id = 1L;
//
//        Task task = repository.findById(id).get();
//
//        assertEquals(id, task.getId());
//        assertEquals("title", task.getTitle());
//        assertEquals("description", task.getDescription());
//        assertFalse(task.isCompleted());
//    }
//
//    @Test
//    @DisplayName("Получение всех задач с пагинацией")
//    @Sql(scripts = "/sql/create-table-task.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
//    @Sql(scripts = "/sql/delete-table-task.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
//    void findAllTaskTest() {
//        int limit = 2;
//        int offset = 0;
//
//        List<Task> all = repository.findAll(limit, offset);
//
//        Task task = all.get(0);
//
//        assertEquals(1, all.size());
//        assertEquals("title", task.getTitle());
//        assertEquals("description", task.getDescription());
//        assertFalse(task.isCompleted());
//
//    }
//
//    @Test
//    @DisplayName("Сохранение задачи в бд")
//    @Sql(scripts = "/sql/create-table-task.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
//    @Sql(scripts = "/sql/delete-table-task.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
//    void saveTaskTest() {
//        Task task = Task.builder()
//                .title("title").description("description").completed(false).build();
//
//        Task saved = repository.save(task);
//        task.setId(1L);
//
//        assertEquals(saved.getId(), task.getId());
//        assertEquals(task.getTitle(), saved.getTitle());
//        assertEquals(task.getDescription(), saved.getDescription());
//        assertFalse(saved.isCompleted());
//    }
//
//    @Test
//    @DisplayName("Обновление задачи")
//    @Sql(scripts = "/sql/create-table-task.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
//    @Sql(scripts = "/sql/delete-table-task.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
//    void updateTaskTest() {
//        Task task = Task.builder()
//                .id(1L).title("newTitle").description("newDescription").completed(true).build();
//
//        int update = repository.update(task);
//        Task beforeUpdate = repository.findById(1L).get();
//
//        assertEquals(1, update);
//        assertEquals(task.getId(), beforeUpdate.getId());
//        assertEquals(task.getTitle(), beforeUpdate.getTitle());
//        assertEquals(task.getDescription(), beforeUpdate.getDescription());
//        assertTrue(beforeUpdate.isCompleted());
//    }
//
//    @Test
//    @DisplayName("Удаление задачи")
//    @Sql(scripts = "/sql/create-table-task.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
//    @Sql(scripts = "/sql/delete-table-task.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
//    void deleteTaskTest() {
//        Long taskId = 1L;
//
//        int result = repository.delete(taskId);
//
//        assertEquals(1, result);
//    }
//
//    @Test
//    @DisplayName("Количество выполненных задач")
//    @Sql(scripts = "/sql/create-table-task.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
//    @Sql(scripts = "/sql/delete-table-task.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
//    void completedCountTaskTest() {
//
//        int count = repository.completedCountAllTasks();
//
//        assertEquals(0, count);
//    }
//
//    @Test
//    @DisplayName("Колличество задач в бд")
//    @Sql(scripts = "/sql/create-table-task.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
//    @Sql(scripts = "/sql/delete-table-task.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
//    void countAllTaskTest() {
//
//        long count = repository.countAllTasks();
//
//        assertEquals(1, count);
//    }

}
