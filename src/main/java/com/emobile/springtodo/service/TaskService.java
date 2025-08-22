package com.emobile.springtodo.service;

import com.emobile.springtodo.dto.request.TaskRequest;
import com.emobile.springtodo.dto.request.TaskUpdateRequest;
import com.emobile.springtodo.dto.response.TaskResponse;
import com.emobile.springtodo.entity.Task;
import com.emobile.springtodo.exception.exceptions.NotFoundException;
import com.emobile.springtodo.mapper.TaskMapper;
import com.emobile.springtodo.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;

    @Transactional
    public Long createTask(TaskRequest dto) {
        Task entity = taskMapper.toEntity(dto);
        return taskRepository.save(entity);
    }

    @Transactional
    public void update(Long id, TaskUpdateRequest dto) {
        Task entityById = getEntityById(id);
        entityById.setTitle(dto.getTitle() != null
                ? dto.getTitle() : entityById.getTitle());
        entityById.setDescription(dto.getDescription() != null
                ? dto.getDescription() : entityById.getDescription());
        entityById.setCompleted(dto.isCompleted() == entityById.isCompleted()
                ? dto.isCompleted() : entityById.isCompleted());
        taskRepository.save(entityById);
    }

    @Transactional
    public void delete(Long id) {
        getEntityById(id);
        taskRepository.delete(id);
    }

    public TaskResponse getById(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Task not found"));
        return taskMapper.toResponseDTO(task);
    }

    public List<TaskResponse> getAll(int limit, int offset) {
        return taskRepository.findAll(limit, offset).stream()
                .map(taskMapper::toResponseDTO)
                .toList();
    }

    private Task getEntityById(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Task not found"));
    }
}
