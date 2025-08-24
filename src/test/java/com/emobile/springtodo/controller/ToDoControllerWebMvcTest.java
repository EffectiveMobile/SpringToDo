package com.emobile.springtodo.controller;

import com.emobile.springtodo.dto.request.ToDoRequestDto;
import com.emobile.springtodo.dto.response.DeleteResponseDto;
import com.emobile.springtodo.dto.response.ToDoResponseDto;
import com.emobile.springtodo.entity.ToDo;
import com.emobile.springtodo.exception.ToDoNotFoundException;
import com.emobile.springtodo.service.ToDoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static com.emobile.springtodo.util.TestDataFactory.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ToDoController.class)
class ToDoControllerWebMvcTest {
    /*
    private static final String FIXED_ID = "00000000-0000-0000-0000-000000000001";
    this format will not work, as it is checked by validation @UUID
    */
    private static final String FIXED_ID = "1fcc470d-a691-4d0d-9a23-b8b455c5f586";
    private static final LocalDateTime FIXED_DATE = LocalDateTime.of(2026, 1, 1, 12, 0);


    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ToDoService toDoService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("POST /todos - should create todo")
    void testCreateTodo() throws Exception {
        ToDo entity = createToDo(FIXED_ID, "Test Task", FIXED_DATE, false);
        ToDoRequestDto request = createRequestDto(FIXED_ID, FIXED_DATE, false);
        ToDoResponseDto response = createResponseDto(entity);

        Mockito.when(toDoService.save(any(ToDoRequestDto.class))).thenReturn(response);

        mockMvc.perform(post("/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(response.id().toString()))
                .andExpect(jsonPath("$.description").value("Test Task"))
                .andExpect(jsonPath("$.done").value(false));
    }

    @Test
    @DisplayName("GET /todos/{id} - should return todo")
    void testFindById() throws Exception {
        ToDo entity = createToDo(FIXED_ID, "Test", FIXED_DATE, false);
        ToDoResponseDto response = createResponseDto(entity);

        Mockito.when(toDoService.findById(eq(UUID.fromString(FIXED_ID)))).thenReturn(response);

        mockMvc.perform(get("/todos/" + FIXED_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(FIXED_ID))
                .andExpect(jsonPath("$.description").value("Test"));
    }

    @Test
    @DisplayName("GET /todos/{id} - should return 404 if not found")
    void testFindById_NotFound() throws Exception {
        Mockito.when(toDoService.findById(eq(UUID.fromString(FIXED_ID)))).thenThrow(new ToDoNotFoundException(UUID.fromString(FIXED_ID)));

        mockMvc.perform(get("/todos/" + FIXED_ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    @DisplayName("PUT /todos/{id} - should update todo")
    void testUpdateTodo() throws Exception {
        ToDo entity = createToDo(FIXED_ID, "Updated Task", FIXED_DATE, true);
        ToDoRequestDto request = createRequestDto(FIXED_ID, FIXED_DATE, true);
        ToDoResponseDto response = createResponseDto(entity);

        Mockito.when(toDoService.update(any(ToDoRequestDto.class), eq(UUID.fromString(FIXED_ID)))).thenReturn(response);

        mockMvc.perform(put("/todos/" + FIXED_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Updated Task"))
                .andExpect(jsonPath("$.done").value(true));
    }

    @Test
    @DisplayName("DELETE /todos/{id} - should delete todo")
    void testDeleteTodo() throws Exception {
        DeleteResponseDto deleteResponse = DeleteResponseDto.builder()
                .message("ToDo has been deleted successfully")
                .id(UUID.fromString(FIXED_ID))
                .build();
        
        Mockito.when(toDoService.delete(eq(UUID.fromString(FIXED_ID)))).thenReturn(deleteResponse);

        mockMvc.perform(delete("/todos/" + FIXED_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("ToDo has been deleted successfully"))
                .andExpect(jsonPath("$.id").value(FIXED_ID));
    }

    @Test
    @DisplayName("GET /todos/all - should return list of todos")
    void testFindAll() throws Exception {
        ToDo entity = createToDo(FIXED_ID, "Task", FIXED_DATE, false);
        ToDoResponseDto dto = createResponseDto(entity);

        Mockito.when(toDoService.findAll(10, 0)).thenReturn(List.of(dto));

        mockMvc.perform(get("/todos")
                        .param("limit", "10")
                        .param("offset", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].description").value("Task"));
    }

    @Test
    @DisplayName("POST /todos - should return 400 on invalid request")
    void testValidationError() throws Exception {
        ToDoRequestDto invalidRequest = new ToDoRequestDto("", null, false);

        mockMvc.perform(post("/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    @DisplayName("GET /todos - should return 400 on invalid pagination parameters")
    void testInvalidPaginationParameters() throws Exception {
        mockMvc.perform(get("/todos")
                        .param("limit", "0")
                        .param("offset", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("findAll.limit: must be greater than 0"));
    }
}
