package com.emobile.springtodo.controller;

import com.emobile.springtodo.dto.request.TaskRequest;
import com.emobile.springtodo.dto.response.TaskResponse;
import com.emobile.springtodo.dto.request.TaskUpdateRequest;
import com.emobile.springtodo.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/tasks")
public class TaskController {

    private final TaskService taskService;

    @PostMapping()
    @Operation(description = "Create task")
    public Long createTask(@Valid @RequestBody TaskRequest request) {
        return taskService.createTask(request);
    }

    @PutMapping("/{id}")
    @Operation(description = "Update Task")
    public void update(@PathVariable Long id, @Valid @RequestBody TaskUpdateRequest request) {
        taskService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(description = "Delete Task")
    public void delete(@PathVariable Long id) {
        taskService.delete(id);
    }

    @GetMapping("/{id}")
    @Operation(description = "Get Task by id")
    public TaskResponse getById(Long id) {
        return taskService.getById(id);
    }

    @GetMapping
    @Operation(description = "Get all Task")
    public List<TaskResponse> getAll(@RequestParam(defaultValue = "10") int limit,
                                     @RequestParam(defaultValue = "0") int offset) {
        return taskService.getAll(limit, offset);
    }
}
