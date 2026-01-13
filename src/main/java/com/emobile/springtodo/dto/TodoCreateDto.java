package com.emobile.springtodo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;


@Data
@Schema(description = "Объект задачи (Todo) создание")
@AllArgsConstructor
public class TodoCreateDto {

    @Schema(example = "Изучить Spring Security")
    @NotBlank
    private String title;

    @Schema(example = "Изучить основы аутентификации и авторизации")
    @NotBlank
    private String description;

}
