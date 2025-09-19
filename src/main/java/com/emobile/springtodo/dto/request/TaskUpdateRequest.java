package com.emobile.springtodo.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TaskUpdateRequest {
    @Schema(name = "title", description = "Для изменения поля title")
    private String title;
    @Schema(name = "description", description = "Для изменения поля description")
    private String description;
    @Schema(name = "completed", description = "Для изменения статуса задачи")
    private boolean completed;
}
