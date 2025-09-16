package com.emobile.springtodo.controller;

import com.emobile.springtodo.dto.TodoCreateDto;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.skyscreamer.jsonassert.JSONAssert;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@DisplayName("Интеграционные тесты контроллера задач")
@Sql(scripts = "/sql/cleanup.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
class TodoControllerIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private String asJsonString(final Object obj) throws Exception {
        return new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(obj);
    }

    @Test
    @DisplayName("Должен успешно создать задачу с ролью ADMIN")
    @WithMockUser(roles = "ADMIN")
    @Sql(scripts = {"/sql/cleanup.sql", "/sql/insert-base-data.sql"}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    void shouldCreateTodoAsAdmin() throws Exception {
        TodoCreateDto dto = new TodoCreateDto("Test Todo", "Test Description");

        String result = mockMvc.perform(post("/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJsonString(dto)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String expectedJson = """
            {
                "title": "Test Todo",
                "description": "Test Description",
                "status": "CREATED"
            }
            """;

        JSONAssert.assertEquals(expectedJson, result, false);
    }

    @Test
    @DisplayName("Должен вернуть 403 при попытке создания задачи без роли ADMIN")
    @WithMockUser(roles = "USER")
    @Sql(scripts = {"/sql/cleanup.sql", "/sql/insert-base-data.sql"}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    void shouldReturnForbiddenWhenNonAdminCreatesTodo() throws Exception {
        TodoCreateDto dto = new TodoCreateDto("Test Todo", "Test Description");

        MvcResult result = mockMvc.perform(post("/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJsonString(dto)))
                .andExpect(status().isForbidden())
                .andReturn();

        String response = result.getResponse().getContentAsString();
        assertTrue(response.contains("Access Denied"));
    }

    @Test
    @DisplayName("Должен успешно удалить задачу пользователя")
    @Sql(scripts = {"/sql/cleanup.sql", "/sql/insert-base-data.sql", "/sql/insert-user-todo-for-removal.sql"}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    void shouldRemoveTodoFromUser() throws Exception {
        String result = mockMvc.perform(delete("/todos/my")
                        .with(user("testuser").password("password").roles("USER"))
                        .param("todoName", "Todo to remove"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Assertions.assertTrue(Boolean.parseBoolean(result));
    }

    @Test
    @DisplayName("Должен вернуть 404 при попытке удаления несуществующей задачи пользователя")
    @Sql(scripts = {"/sql/cleanup.sql", "/sql/insert-base-data.sql", "/sql/insert-user.sql"}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    void shouldReturnNotFoundWhenRemovingNonExistentTodo() throws Exception {
        MvcResult result = mockMvc.perform(delete("/todos/my")
                        .with(user("testuser").password("password").roles("USER"))
                        .param("todoName", "NonExistentTodo"))
                .andExpect(status().isNotFound())
                .andReturn();

        String response = result.getResponse().getContentAsString();
        assertTrue(response.contains("not found"));
    }

    @Test
    @DisplayName("Должен успешно обновить статус задачи")
    @Sql(scripts = {"/sql/cleanup.sql", "/sql/insert-base-data.sql", "/sql/insert-user-todo-for-status.sql"}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    void shouldUpdateTodoStatus() throws Exception {
        String result = mockMvc.perform(put("/todos/status")
                        .with(user("testuser").password("password").roles("USER"))
                        .param("status", "CREATED")
                        .param("title", "Status Todo"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Assertions.assertTrue(Boolean.parseBoolean(result));
    }

    @Test
    @DisplayName("Должен вернуть 404 при попытке обновления статуса несуществующей задачи")
    @Sql(scripts = {"/sql/cleanup.sql", "/sql/insert-base-data.sql", "/sql/insert-user.sql"}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    void shouldReturnNotFoundWhenUpdatingNonExistentTodoStatus() throws Exception {
        MvcResult result = mockMvc.perform(put("/todos/status")
                        .with(user("testuser").password("password").roles("USER"))
                        .param("status", "CREATED")
                        .param("title", "NonExistentTodo"))
                .andExpect(status().isNotFound())
                .andReturn();

        String response = result.getResponse().getContentAsString();
        assertTrue(response.contains("not found"));
    }

    @Test
    @DisplayName("Должен успешно удалить задачу с ролью ADMIN")
    @WithMockUser(roles = "ADMIN")
    @Sql(scripts = {"/sql/cleanup.sql", "/sql/insert-base-data.sql", "/sql/insert-todo-for-deletion.sql"}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    void shouldDeleteTodo() throws Exception {
        mockMvc.perform(delete("/todos/1"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Должен вернуть 403 при попытке удаления задачи без роли ADMIN")
    @WithMockUser(roles = "USER")
    @Sql(scripts = {"/sql/cleanup.sql", "/sql/insert-base-data.sql", "/sql/insert-todo-for-deletion.sql"}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    void shouldReturnForbiddenWhenNonAdminDeletesTodo() throws Exception {
        mockMvc.perform(delete("/todos/1"))
                .andExpect(status().isForbidden());
    }
}