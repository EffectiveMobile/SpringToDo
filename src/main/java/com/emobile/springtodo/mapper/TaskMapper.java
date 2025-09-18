package com.emobile.springtodo.mapper;

import com.emobile.springtodo.dto.request.TaskRequest;
import com.emobile.springtodo.dto.response.TaskResponse;
import com.emobile.springtodo.entity.Task;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TaskMapper {

    Task toEntity(TaskRequest response);
    TaskResponse toResponseDTO(Task task);
}
