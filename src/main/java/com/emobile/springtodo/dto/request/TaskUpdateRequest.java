package com.emobile.springtodo.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TaskUpdateRequest {
    @Schema(name = "title", description = "to change the Title field")
    private String title;
    @Schema(name = "description", description = "to change the Description field")
    private String description;
    @Schema(name = "completed", description = "to change the Completed field")
    private boolean completed;
}
