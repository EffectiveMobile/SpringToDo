package com.emobile.springtodo.controller;


import com.emobile.springtodo.controller.api.TaskApi;
import com.emobile.springtodo.dto.TaskRequest;
import com.emobile.springtodo.dto.TaskResponse;
import com.emobile.springtodo.service.TaskService;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class TaskController implements TaskApi {

    private final TaskService service;

    public TaskController(TaskService service) {
        this.service = service;
    }

    @Override
    public List<TaskResponse> getAll(int limit, int offset) {
        return service.getAll(limit, offset);
    }

    @Override
    public TaskResponse getById(Long id) {
        return service.getById(id);
    }

    @Override
    public Long create(TaskRequest request) {
        return service.create(request);
    }

    @Override
    public void update(Long id, TaskRequest request) {
        service.update(id, request);
    }

    @Override
    public void delete(Long id) {
        service.delete(id);
    }
}
