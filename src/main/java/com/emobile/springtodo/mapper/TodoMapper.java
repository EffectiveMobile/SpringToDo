package com.emobile.springtodo.mapper;

import com.emobile.springtodo.dto.TodoDto;
import com.emobile.springtodo.model.Todo;
import org.mapstruct.Mapper;


@Mapper(componentModel = "spring")
public interface TodoMapper {

    TodoDto toDto(Todo todo);

}

