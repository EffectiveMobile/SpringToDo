package com.emobile.springtodo.service;

import com.emobile.springtodo.dto.TaskRequest;
import com.emobile.springtodo.dto.TaskResponse;
import com.emobile.springtodo.entity.Tasks;
import com.emobile.springtodo.exception.NotFoundException;
import com.emobile.springtodo.mapper.TaskMapper;
import com.emobile.springtodo.repository.TaskRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TaskService {

    private final TaskRepository repository;
    private final TaskMapper mapper;

    public TaskService(TaskRepository repository, TaskMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public List<TaskResponse> getAll(int limit, int offset) {
        Pageable pageable = PageRequest.of(offset / limit, limit,
                Sort.by(Sort.Direction.DESC, "createdAt"));
        return repository.findAll(pageable).stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Cacheable(value = "tasks", key = "#id")
    public TaskResponse getById(Long id) {
        Tasks tasks = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Task not found with id: " + id));
        return mapper.toResponse(tasks);
    }

    public Long create(TaskRequest request) {
        Tasks tasks = mapper.toEntity(request);
        return repository.save(tasks).getId();
    }

    @CacheEvict(value = "tasks", key = "#id")
    public void update(Long id, TaskRequest request) {
        Tasks existing = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Task not found with id: " + id));

        existing.setTitle(request.getTitle());
        existing.setDescription(request.getDescription());
        existing.setCompleted(request.isCompleted());

        repository.save(existing);
    }

    @CacheEvict(value = "tasks", key = "#id")
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new NotFoundException("Task not found with id: " + id);
        }
        repository.deleteById(id);
    }

    public int countCompleted() {
        return repository.countCompleted();
    }
}