package com.emobile.springtodo.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TaskRequest {
    @Schema(name = "title", description = "Title for Task")
    @NotBlank(message = "Поле Title не может быть пустым!")
    private String title;
    @Schema(name = "description", description = "Description for Task")
    @NotBlank(message = "Поле Description не может быть пустым!")
    private String description;
    private boolean completed;
}
