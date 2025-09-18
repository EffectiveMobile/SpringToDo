package com.emobile.springtodo.service;

import com.emobile.springtodo.dto.request.TaskRequest;
import com.emobile.springtodo.dto.request.TaskUpdateRequest;
import com.emobile.springtodo.dto.response.PageResponse;
import com.emobile.springtodo.dto.response.TaskResponse;
import com.emobile.springtodo.entity.Task;
import com.emobile.springtodo.exception.exceptions.NotFoundException;
import com.emobile.springtodo.mapper.TaskMapper;
import com.emobile.springtodo.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;

    @Transactional
    @CacheEvict(value = "tasks", allEntries = true)
    public TaskResponse createTask(TaskRequest dto) {
        Task entity = taskMapper.toEntity(dto);
        return taskMapper.toResponseDTO(taskRepository.save(entity));
    }

    @Transactional
    @CachePut(value = "tasks", key = "#id")
    public TaskResponse update(Long id, TaskUpdateRequest dto) {
        Task entityById = getEntityById(id);
        entityById.setTitle(dto.getTitle() != null
                ? dto.getTitle() : entityById.getTitle());
        entityById.setDescription(dto.getDescription() != null
                ? dto.getDescription() : entityById.getDescription());
        entityById.setCompleted(dto.isCompleted() == entityById.isCompleted()
                ? dto.isCompleted() : entityById.isCompleted());
        taskRepository.save(entityById);
        return taskMapper.toResponseDTO(taskRepository.save(entityById));
    }

    @Transactional
    @CacheEvict(value = "tasks", key = "#id")
    public void delete(Long id) {
        getEntityById(id);
        taskRepository.deleteById(id);
    }

    @Cacheable(value = "tasks", key = "#id")
    public TaskResponse getById(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Task not found"));
        return taskMapper.toResponseDTO(task);
    }

    @Cacheable(value = "PageTasks", key = "#limit + '-' + #offset")
    public Page<TaskResponse> getAll(int page, int size) {
        Page<Task> tasks = taskRepository.findAll(PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id")));
        return tasks.map(taskMapper::toResponseDTO);
    }

    private Task getEntityById(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Task not found"));
    }
}
