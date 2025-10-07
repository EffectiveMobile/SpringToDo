package com.emobile.springtodo.service.impl;

import com.emobile.springtodo.dto.request.ToDoRequestDto;
import com.emobile.springtodo.dto.response.DeleteResponseDto;
import com.emobile.springtodo.dto.response.ToDoResponseDto;
import com.emobile.springtodo.entity.ToDo;
import com.emobile.springtodo.exception.ToDoNotFoundException;
import com.emobile.springtodo.mapper.ToDoMapper;
import com.emobile.springtodo.repository.ToDoRepository;
import com.emobile.springtodo.service.ToDoService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ToDoServiceImpl implements ToDoService {
    private final ToDoRepository toDoRepository;
    private final ToDoMapper toDoMapper;

    @Override
    @CachePut(value = "todos", key = "#result.id")
    @CacheEvict(value = "todosList", allEntries = true)
    public ToDoResponseDto save(ToDoRequestDto toDoRequestDto) {
        ToDo forSave = toDoMapper.fromRequestToEntity(toDoRequestDto);
        ToDo saved = toDoRepository.save(forSave);
        return toDoMapper.fromEntityToResponseDto(saved);
    }

    @Override
    @Cacheable(value = "todos", key = "#id")
    public ToDoResponseDto findById(UUID id) {
        return toDoRepository.findById(id)
                .map(toDoMapper::fromEntityToResponseDto)
                .orElseThrow(() -> new ToDoNotFoundException(id));
    }

    @Override
    @CachePut(value = "todos", key = "#result.id")
    @CacheEvict(value = "todosList", allEntries = true)
    public ToDoResponseDto update(ToDoRequestDto toDoRequestDto, UUID id) {
        ToDo existing = toDoRepository.findById(id)
                .orElseThrow(() -> new ToDoNotFoundException(id));
        existing.setDescription(toDoRequestDto.description());
        existing.setExpirationDate(toDoRequestDto.expirationDate());
        existing.setDone(toDoRequestDto.done());
        ToDo saved = toDoRepository.save(existing);
        return toDoMapper.fromEntityToResponseDto(saved);
    }


    @Override
    @Caching(evict = {
            @CacheEvict(value = "todos", key = "#id"),
            @CacheEvict(value = "todosList", allEntries = true)
    })
    public DeleteResponseDto delete(UUID id) {
        toDoRepository.deleteById(id);
        return DeleteResponseDto.builder()
                .message("ToDo has been deleted successfully")
                .id(id)
                .build();
    }

    @Override
    public List<ToDoResponseDto> findAll(int limit, int offset) {
        Pageable pageable = PageRequest.of(offset / limit, limit);
        List<ToDo> todos = toDoRepository.findAllBy(pageable);
        return todos.stream()
                .map(toDoMapper::fromEntityToResponseDto)
                .toList();
    }

}
