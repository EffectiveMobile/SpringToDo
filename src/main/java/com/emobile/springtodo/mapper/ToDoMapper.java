package com.emobile.springtodo.mapper;

import com.emobile.springtodo.dto.request.ToDoRequestDto;
import com.emobile.springtodo.dto.response.ToDoResponseDto;
import com.emobile.springtodo.entity.ToDo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ToDoMapper {
    @Mapping(target = "id", ignore = true)
    ToDo fromRequestToEntity(ToDoRequestDto toDoRequestDto);

    ToDoResponseDto fromEntityToResponseDto(ToDo toDo);
}