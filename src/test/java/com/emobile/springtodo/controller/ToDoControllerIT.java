package com.emobile.springtodo.controller;

import com.emobile.springtodo.dto.request.ToDoRequestDto;
import com.emobile.springtodo.dto.response.ToDoResponseDto;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import org.springframework.test.context.jdbc.Sql;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertFalse;
import org.skyscreamer.jsonassert.JSONAssert;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@DisplayName("Integration tests for ToDoController")
public class ToDoControllerIT {

    @Autowired
    private TestRestTemplate restTemplate;

    @Container
    public static PostgreSQLContainer<?> postgresContainer = new PostgreSQLContainer<>("postgres:15")
            .withDatabaseName("testdb")
            .withUsername("testname")
            .withPassword("testpass");

    // u can use @ServiceConnection on your container and don't configure this
    static {
        postgresContainer.start();
        System.setProperty("spring.datasource.url", postgresContainer.getJdbcUrl());
        System.setProperty("spring.datasource.username", postgresContainer.getUsername());
        System.setProperty("spring.datasource.password", postgresContainer.getPassword());
    }

    @AfterAll
    public static void closeContainer() {
        postgresContainer.close();
    }

    @Test
    @DisplayName("GET /todos/{id} - invalid UUID returns 400")
    void testGetTodoInvalidUUID() throws Exception {
        String invalidId = "abc-123";
        ResponseEntity<String> response = restTemplate.getForEntity("/todos/" + invalidId, String.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        JSONAssert.assertEquals("{\"message\":\"Invalid UUID format: abc-123\"}", response.getBody(), false);
    }

    @Test
    @DisplayName("GET /todos/{id} - non-existing ID returns 404")
    void testGetTodoNotFound() throws Exception {
        String id = UUID.randomUUID().toString();
        ResponseEntity<String> response = restTemplate.getForEntity("/todos/" + id, String.class);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        JSONAssert.assertEquals("{\"message\":\"ToDo with id " + id + " not found\"}", response.getBody(), false);
    }

    @Test
    @DisplayName("POST /todos - should create todo")
    void testCreateTodo() {
        ToDoRequestDto request = ToDoRequestDto.builder()
                .description("Integration Task")
                .expirationDate(LocalDateTime.now().plusDays(1))
                .done(false)
                .build();

        ResponseEntity<ToDoResponseDto> response = restTemplate.postForEntity("/todos", request, ToDoResponseDto.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody().id());
        assertEquals("Integration Task", response.getBody().description());
        assertFalse(response.getBody().done());
    }

    @Test
    @DisplayName("POST /todos - invalid data returns 400")
    void testCreateTodoValidationError() throws Exception {
        ToDoRequestDto invalidRequest = ToDoRequestDto.builder()
                .description("")
                .expirationDate(LocalDateTime.now().minusDays(1))
                .done(false)
                .build();

        ResponseEntity<String> response = restTemplate.postForEntity("/todos", invalidRequest, String.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().contains("Description must contain from 1 to 255 characters"));
        assertTrue(response.getBody().contains("Description can not be blank"));
        assertTrue(response.getBody().contains("Expiration date must be in future"));
    }

    @Test
    @Sql(scripts = "/test-data/todos.sql")
    @DisplayName("PUT /todos/{id} - should update todo")
    void testUpdateTodo() {
        String id = "1fcc470d-a691-4d0d-9a23-b8b455c5f586";
        ToDoRequestDto request = ToDoRequestDto.builder()
                .description("Updated Task")
                .expirationDate(LocalDateTime.now().plusDays(2))
                .done(true)
                .build();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<ToDoRequestDto> entity = new HttpEntity<>(request, headers);
        ResponseEntity<ToDoResponseDto> response = restTemplate.exchange("/todos/" + id, HttpMethod.PUT, entity, ToDoResponseDto.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Updated Task", response.getBody().description());
        assertTrue(response.getBody().done());
    }

    @Test
    @DisplayName("PUT /todos/{id} - non-existing todo returns 404")
    void testUpdateTodoNotFound() throws Exception {
        String id = UUID.randomUUID().toString();
        ToDoRequestDto request = ToDoRequestDto.builder()
                .description("Updated Task")
                .expirationDate(LocalDateTime.now().plusDays(2))
                .done(true)
                .build();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<ToDoRequestDto> entity = new HttpEntity<>(request, headers);
        ResponseEntity<String> response = restTemplate.exchange("/todos/" + id, HttpMethod.PUT, entity, String.class);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        JSONAssert.assertEquals("{\"message\":\"ToDo with id " + id + " not found\"}", response.getBody(), false);
    }

    @Test
    @Sql(scripts = "/test-data/todos.sql")
    @DisplayName("DELETE /todos/{id} - should delete todo")
    void testDeleteTodo() throws Exception {
        String id = "1fcc470d-a691-4d0d-9a23-b8b455c5f586";
        ResponseEntity<String> response = restTemplate.exchange("/todos/" + id, HttpMethod.DELETE, null, String.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        JSONAssert.assertEquals("{\"message\":\"ToDo has been deleted successfully\",\"id\":\"" + id + "\"}", response.getBody(), false);
    }

    @Test
    @DisplayName("DELETE /todos/{id} - non-existing todo returns 404")
    void testDeleteTodoNotFound() throws Exception {
        String id = UUID.randomUUID().toString();
        ResponseEntity<String> response = restTemplate.exchange("/todos/" + id, HttpMethod.DELETE, null, String.class);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        JSONAssert.assertEquals("{\"message\":\"ToDo with id " + id + " not found\"}", response.getBody(), false);
    }
}
