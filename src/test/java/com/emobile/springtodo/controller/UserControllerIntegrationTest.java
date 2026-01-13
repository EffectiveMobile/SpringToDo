package com.emobile.springtodo.controller;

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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@DisplayName("Интеграционные тесты контроллера пользователей")
@Sql(scripts = "/sql/cleanup.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
class UserControllerIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Должен успешно вернуть список пользователей с ролью ADMIN")
    @WithMockUser(roles = "ADMIN")
    @Sql(scripts = {"/sql/cleanup.sql", "/sql/insert-base-data.sql", "/sql/insert-user.sql"}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    void shouldGetAllUsersAsAdmin() throws Exception {
        String result = mockMvc.perform(get("/users")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String expectedJson = """
                [
                    {
                        "username": "testuser",
                        "password": "password"
                    }
                ]
                """;

        JSONAssert.assertEquals(expectedJson, result, false);
    }

    @Test
    @DisplayName("Должен вернуть 403 при попытке получить список пользователей без роли ADMIN")
    @WithMockUser(roles = "USER")
    @Sql(scripts = {"/sql/cleanup.sql", "/sql/insert-base-data.sql", "/sql/insert-user.sql"}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    void shouldReturnForbiddenWhenNonAdminGetsAllUsers() throws Exception {
        MvcResult result = mockMvc.perform(get("/users")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden())
                .andReturn();

        String response = result.getResponse().getContentAsString();
        assertTrue(response.contains("Access Denied"));
    }

    @Test
    @DisplayName("Должен успешно удалить текущего пользователя")
    @Sql(scripts = {"/sql/cleanup.sql", "/sql/insert-base-data.sql", "/sql/insert-user.sql"}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    void shouldDeleteCurrentUser() throws Exception {
        mockMvc.perform(delete("/users")
                        .with(user("testuser").password("password").roles("USER")))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Должен вернуть 404 при попытке удаления несуществующего пользователя")
    @Sql(scripts = {"/sql/cleanup.sql", "/sql/insert-base-data.sql"}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    void shouldReturnNotFoundWhenDeletingNonExistentUser() throws Exception {
        MvcResult result = mockMvc.perform(delete("/users")
                        .with(user("nonexistent").password("password").roles("USER")))
                .andExpect(status().isNotFound())
                .andReturn();

        String response = result.getResponse().getContentAsString();
        assertTrue(response.contains("not found"));
    }

    @Test
    @DisplayName("Должен успешно удалить пользователя по ID с ролью ADMIN")
    @WithMockUser(roles = "ADMIN")
    @Sql(scripts = {"/sql/cleanup.sql", "/sql/insert-base-data.sql", "/sql/insert-user.sql"}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    void shouldDeleteUserByIdAsAdmin() throws Exception {
        mockMvc.perform(delete("/users/1"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Должен вернуть 403 при попытке удаления пользователя по ID без роли ADMIN")
    @WithMockUser(roles = "USER")
    @Sql(scripts = {"/sql/cleanup.sql", "/sql/insert-base-data.sql", "/sql/insert-user.sql"}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    void shouldReturnForbiddenWhenNonAdminDeletesUserById() throws Exception {
        mockMvc.perform(delete("/users/1"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Должен вернуть 404 при попытке удаления несуществующего пользователя по ID")
    @WithMockUser(roles = "ADMIN")
    @Sql(scripts = {"/sql/cleanup.sql", "/sql/insert-base-data.sql"}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    void shouldReturnNotFoundWhenDeletingNonExistentUserById() throws Exception {
        MvcResult result = mockMvc.perform(delete("/users/999"))
                .andExpect(status().isNotFound())
                .andReturn();

        String response = result.getResponse().getContentAsString();
        assertTrue(response.contains("not found"));
    }
}