package com.emobile.springtodo.mapper;

import com.emobile.springtodo.dto.TaskRequest;
import com.emobile.springtodo.dto.TaskResponse;
import com.emobile.springtodo.entity.Tasks;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface TaskMapper {

    TaskResponse toResponse(Tasks tasks);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", expression = "java(java.time.LocalDateTime.now())")
    Tasks toEntity(TaskRequest request);
}
