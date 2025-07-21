package com.emobile.springtodo.controller.api;

import com.emobile.springtodo.dto.TaskRequest;
import com.emobile.springtodo.dto.TaskResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Task API", description = "Управление задачами TODO")
@RequestMapping("/api/v1/tasks")
public interface TaskApi {

    @GetMapping
    @Operation(summary = "Получить все задачи")
    List<TaskResponse> getAll(
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "0") int offset
    );

    @GetMapping("/{id}")
    @Operation(summary = "Получить задачу по ID")
    TaskResponse getById(@PathVariable Long id);

    @PostMapping
    @Operation(summary = "Создать новую задачу")
    Long create(@Valid @RequestBody TaskRequest request);

    @PutMapping("/{id}")
    @Operation(summary = "Обновить задачу")
    void update(@PathVariable Long id, @Valid @RequestBody TaskRequest request);

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить задачу")
    void delete(@PathVariable Long id);
}

