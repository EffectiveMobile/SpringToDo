package com.emobile.springtodo.controller;

import com.emobile.springtodo.dto.request.TaskRequest;
import com.emobile.springtodo.dto.request.TaskUpdateRequest;
import com.emobile.springtodo.dto.response.PageResponse;
import com.emobile.springtodo.dto.response.TaskResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/api/v1/tasks")
public interface TaskController {

    @PostMapping()
    @Operation(
            summary = "Создать задачу",
            description = "Создаёт новую задачу и возвращает её идентификатор.",
            tags = {"Задачи"}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Задача успешно создана",
                    content = @Content(schema = @Schema(implementation = Long.class))),
            @ApiResponse(responseCode = "400", description = "Некорректные данные запроса",
                    content = @Content)
    })
    public TaskResponse createTask(@Valid @RequestBody TaskRequest request);

    @PutMapping("/{id}")
    @Operation(
            summary = "Обновить задачу",
            description = "Обновляет задачу по её идентификатору.",
            tags = {"Задачи"}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Задача успешно обновлена"),
            @ApiResponse(responseCode = "404", description = "Задача не найдена", content = @Content)
    })
    public void update(@PathVariable Long id, @Valid @RequestBody TaskUpdateRequest request);


    @DeleteMapping("/{id}")
    @Operation(
            summary = "Удалить задачу",
            description = "Удаляет задачу по её идентификатору.",
            tags = {"Задачи"}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Задача успешно удалена"),
            @ApiResponse(responseCode = "404", description = "Задача не найдена", content = @Content)
    })
    public void delete(@PathVariable Long id);

    @GetMapping("/{id}")
    @Operation(
            summary = "Получить задачу по ID",
            description = "Возвращает информацию о задаче по её идентификатору.",
            tags = {"Задачи"}
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Задача найдена",
                    content = @Content(schema = @Schema(implementation = TaskResponse.class))),
            @ApiResponse(responseCode = "404", description = "Задача не найдена", content = @Content)
    })
    public TaskResponse getById(@PathVariable Long id);

    @GetMapping
    @Operation(summary = "Получить все задачи",
            description = "Постраничное получение всех задач",
            tags = {"Задачи"})
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список задач получен",
                    content = @Content(schema = @Schema(implementation = PageResponse.class)))
    })
    public Page getAll(@RequestParam(defaultValue = "10") int limit,
                       @RequestParam(defaultValue = "0") int offset);
}
