package com.emobile.springtodo.dto;

import com.emobile.springtodo.enums.Status;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;


@Data
@Builder
@Schema(description = "Объект задачи (Todo) ответ")
public class TodoDto {

    @Schema(example = "Изучить Spring Security")
    private String title;

    @Schema(example = "Изучить основы аутентификации и авторизации")
    private String description;

    @Schema(example = "IN_PROGRESS")
    private Status status;

}
