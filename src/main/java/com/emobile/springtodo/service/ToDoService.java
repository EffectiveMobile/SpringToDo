package com.emobile.springtodo.service;

import com.emobile.springtodo.dto.request.ToDoRequestDto;
import com.emobile.springtodo.dto.response.DeleteResponseDto;
import com.emobile.springtodo.dto.response.ToDoResponseDto;

import java.util.List;
import java.util.UUID;

public interface ToDoService {
    ToDoResponseDto save(ToDoRequestDto toDoRequestDto);

    ToDoResponseDto findById(UUID id);

    ToDoResponseDto update(ToDoRequestDto toDoRequestDto, UUID id);

    DeleteResponseDto delete(UUID id);

    List<ToDoResponseDto> findAll(int limit, int offset);
}
