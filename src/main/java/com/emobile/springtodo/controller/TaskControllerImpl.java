package com.emobile.springtodo.controller;

import com.emobile.springtodo.dto.request.TaskRequest;
import com.emobile.springtodo.dto.request.TaskUpdateRequest;
import com.emobile.springtodo.dto.response.TaskResponse;
import com.emobile.springtodo.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class TaskControllerImpl implements TaskController {

    private final TaskService taskService;

    @Override
    public TaskResponse createTask(TaskRequest request) {
        return taskService.createTask(request);
    }

    @Override
    public void update(Long id, TaskUpdateRequest request) {
        taskService.update(id, request);
    }

    @Override
    public void delete(Long id) {
        taskService.delete(id);
    }

    @Override
    public TaskResponse getById(Long id) {
        return taskService.getById(id);
    }

    @Override
    public Page<TaskResponse> getAll(@RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "10") int size) {
        return taskService.getAll(page, size);
    }
}
