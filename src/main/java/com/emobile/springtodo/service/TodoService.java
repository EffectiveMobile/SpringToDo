package com.emobile.springtodo.service;

import com.emobile.springtodo.dto.PageResponse;
import com.emobile.springtodo.dto.TodoCreateDto;
import com.emobile.springtodo.dto.TodoDto;
import com.emobile.springtodo.enums.Status;
import com.emobile.springtodo.exception.TodoIsPresentException;
import com.emobile.springtodo.exception.TodoNotFoundException;
import com.emobile.springtodo.mapper.TodoMapper;
import com.emobile.springtodo.repository.TodoRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.annotation.PostConstruct;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@RequiredArgsConstructor
@Data
@Service
@CacheConfig(cacheNames = "todos")
public class TodoService {

    private final TodoRepository repository;
    private final TodoMapper mapper;
    private final MeterRegistry meterRegistry;

    private Counter todoCreatedCounter;
    private Counter todoDeletedCounter;

    @PostConstruct
    public void initMetrics() {
        this.todoCreatedCounter = Counter.builder("todo.created.total")
                .description("Total number of todos created")
                .register(meterRegistry);

        this.todoDeletedCounter = Counter.builder("todo.deleted.total")
                .description("Total number of todos deleted")
                .register(meterRegistry);

    }

    @CacheEvict(allEntries = true)
    @Transactional
    public TodoDto add(TodoCreateDto dto) {
        TodoDto result = mapper.toDto(repository.create(dto).orElseThrow(() -> new TodoIsPresentException(dto.getTitle())));
        todoCreatedCounter.increment();
        return result;
    }

    @CacheEvict(allEntries = true)
    @Transactional
    public void addTodoUser(String todoTitle, String userName) {
        repository.addTodoToUser(todoTitle, userName);
    }

    @Cacheable(key = "'all_todos_limit_' + #limit + '_offset_' + #offset")
    @Transactional(readOnly = true)
    public PageResponse<TodoDto> getAll(int limit, int offset) {
        List<TodoDto> content = repository
                .findAll(limit, offset)
                .stream()
                .map(mapper::toDto)
                .toList();

        int total = repository.countAllTodos();

        return createPageResponse(content, total, limit, offset);
    }

    @Cacheable(key = "'todos_user_' + #userName + '_limit_' + #limit + '_offset_' + #offset")
    @Transactional(readOnly = true)
    public PageResponse<TodoDto> getTodoByUserName(String userName, int limit, int offset) {
        List<TodoDto> content = repository
                .findTodosByUserName(userName, limit, offset)
                .stream()
                .map(mapper::toDto)
                .toList();

        int total = repository.countTodosByUserName(userName);

        return createPageResponse(content, total, limit, offset);
    }

    @Caching(evict = {
            @CacheEvict(key = "'all_todos_limit_*'"),
            @CacheEvict(key = "'todos_user_' + #username + '_*'")
    })
    @Transactional
    public boolean removeTodoFromUser(String username, String title) {
        if (repository.deleteTodoFromUserByUsername(username, title) != 1) {
            throw new TodoNotFoundException(title);
        }
        return true;
    }

    @Caching(evict = {
            @CacheEvict(key = "'all_todos_limit_*'"),
            @CacheEvict(key = "'todos_user_' + #username + '_*'")
    })
    public boolean updateStatusTodoCurrentUser(String username, Status status, String title) {
        if (repository.updateStatus(username, status, title) != 1) {
            throw new TodoNotFoundException(title);
        }
        return true;
    }

    @CacheEvict(allEntries = true)
    @Transactional
    public void delete(Long id) {
        repository.deleteTodoById(id);
        todoDeletedCounter.increment();
    }

    private <T> PageResponse<T> createPageResponse(List<T> content, int total, int limit, int offset) {
        int currentPage = offset / limit;
        int totalPages = (int) Math.ceil((double) total / limit);
        boolean hasNext = (offset + limit) < total;
        boolean hasPrevious = offset > 0;

        return PageResponse.<T>builder()
                .content(content)
                .total(total)
                .limit(limit)
                .offset(offset)
                .hasNext(hasNext)
                .hasPrevious(hasPrevious)
                .currentPage(currentPage)
                .totalPages(totalPages)
                .build();
    }
}