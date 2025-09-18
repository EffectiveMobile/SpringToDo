package com.emobile.springtodo.controller;


import com.emobile.springtodo.dto.request.TaskRequest;
import com.emobile.springtodo.dto.request.TaskUpdateRequest;
import com.emobile.springtodo.dto.response.PageResponse;
import com.emobile.springtodo.dto.response.TaskResponse;
import com.emobile.springtodo.entity.Task;
import com.emobile.springtodo.repository.TaskRepositoryHibernate;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Testcontainers
@DisplayName("Тесты контроллера")
class TasksControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private TaskRepositoryHibernate taskRepositoryHibernate;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private CacheManager cacheManager;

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

    @AfterEach
    void cleanUp() {
        jdbcTemplate.execute("TRUNCATE TABLE task RESTART IDENTITY");
    }

    @BeforeEach
    void cleanCache() {
        Objects.requireNonNull(cacheManager.getCache("PageTasks")).clear();
    }

    @Test
    @DisplayName("Создание задачи")
    @Sql(scripts = "/sql/create-table-task.sql")
    void createTaskTest() throws Exception {
        Long id = 2L;
        TaskRequest taskRequest = new TaskRequest("title", "description", false);
        var mvcResult = mockMvc.perform(post("/api/v1/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(taskRequest)))
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.title").value(taskRequest.getTitle()))
                .andExpect(jsonPath("$.description").value(taskRequest.getDescription()))
                .andExpect(jsonPath("$.completed").value(taskRequest.isCompleted()))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Обновление задачи")
    @Sql(scripts = "/sql/create-table-task.sql")
    void updateTask() throws Exception {
        Task oldTask = addTask("title", "description", false);
        TaskUpdateRequest taskUpdateRequest = new TaskUpdateRequest("newTitle", "newDescription", true);

        var mvcResult = mockMvc.perform(put("/api/v1/tasks/{id}", oldTask.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(taskUpdateRequest)))
                .andExpect(status().isOk())
                .andReturn();
    }

    @Test
    @Sql(scripts = "/sql/create-table-task.sql")
    @DisplayName("Удаление задачи по id")
    void deleteTaskTest() throws Exception {
        Task task = addTask("title", "description", false);
        var mvcResult = mockMvc.perform(delete("/api/v1/tasks/{id}", task.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(task.getId())))
                .andExpect(status().isOk());
    }

    @Test
    @Sql(scripts = "/sql/create-table-task.sql")
    @DisplayName("Получение задачи по id")
    void getTaskByIdTest() throws Exception {
        Task task = addTask("title", "description", false);
        var mvcResult = mockMvc.perform(get("/api/v1/tasks/{id}", task.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(task.getId())))
                .andExpect(jsonPath("$.id").value(task.getId()))
                .andExpect(jsonPath("$.title").value(task.getTitle()))
                .andExpect(jsonPath("$.description").value(task.getDescription()))
                .andExpect(jsonPath("$.completed").value(task.isCompleted()))
                .andExpect(status().isOk());
    }

    @Test
    @Sql(scripts = "/sql/create-table-task.sql")
    @DisplayName("Получение всех задач с пагинацией")
    void getAllTasksPaged() throws Exception {
        addTask("title", "description", false);
        addTask("title2", "description2", false);
        addTask("title3", "description3", false);

        int limit = 10;
        int offset = 0;

        var mvcResult = mockMvc.perform(get("/api/v1/tasks")
                        .param("limit", String.valueOf(limit))
                        .param("offset", String.valueOf(offset))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        String jsonResponse = mvcResult.getResponse().getContentAsString();

        PageResponse<TaskResponse> pageResponse = objectMapper.readValue(
                jsonResponse, new TypeReference<PageResponse<TaskResponse>>() {
                });

        assertThat(pageResponse.getItems()).hasSize(4);
        assertThat(pageResponse.getLimit()).isEqualTo(limit);
        assertThat(pageResponse.getOffset()).isEqualTo(offset);
        assertThat(pageResponse.getTotalCount()).isEqualTo(4);
        assertThat(pageResponse.getItems().get(0).getTitle()).isEqualTo("title3");
    }

    private Task addTask(String title, String description, boolean completed) {
        Task task = new Task();
        task.setTitle(title);
        task.setDescription(description);
        task.setCompleted(completed);
        Task savedId = taskRepositoryHibernate.save(task);
        task.setId(savedId.getId());
        return task;
    }
}
