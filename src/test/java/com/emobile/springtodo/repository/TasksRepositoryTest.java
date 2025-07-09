package com.emobile.springtodo.repository;

import com.emobile.springtodo.entity.Tasks;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
@DisplayName("TaskRepository Integration Test")
class TasksRepositoryTest {

    @Autowired
    private TaskRepository repository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configure(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @AfterEach
    void cleanUp() {
        jdbcTemplate.execute("DELETE FROM tasks");
    }

    @Test
    @DisplayName("Должен сохранить и найти задачу")
    void shouldSaveAndFindTask() {
        Tasks tasks = new Tasks(null, "Test title", "desc", false, LocalDateTime.now());
        Long id = repository.save(tasks);
        Optional<Tasks> result = repository.findById(id);
        assertThat(result).isPresent();
        assertThat(result.get().getTitle()).isEqualTo("Test title");
    }
}
