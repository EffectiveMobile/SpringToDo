package com.emobile.springtodo.dto;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@Schema(description = "Запрос для аутентификации или регистрации")
@AllArgsConstructor
public class AuthRequest {

    @Schema(example = "admin")
    @NotEmpty
    @Size(min = 3, max = 20)
    private String username;
    @Schema(example = "qwerty12345")
    @NotEmpty
    @Size(min = 6, max = 20)
    private String password;

}
