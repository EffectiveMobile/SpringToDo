package com.emobile.springtodo.controller.openApi;

import com.emobile.springtodo.dto.TodoCreateDto;
import com.emobile.springtodo.dto.TodoDto;
import com.emobile.springtodo.dto.PageResponse;
import com.emobile.springtodo.enums.Status;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "Todos", description = "API для управления задачами")
@SecurityRequirement(name = "bearerAuth")
public interface TodoApi {

    @Operation(summary = "Создать задачу", description = "Создание новой задачи (только для ADMIN)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Задача успешно создана",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = TodoDto.class))),
            @ApiResponse(responseCode = "403", description = "Доступ запрещен",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class))),
            @ApiResponse(responseCode = "400", description = "Неверный формат запроса",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class)))
    })
    @PostMapping
    TodoDto createTodo(@RequestBody TodoCreateDto dto);

    @Operation(summary = "Получить все задачи", description = "Получение списка всех задач с пагинацией (только для ADMIN)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список задач успешно получен",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = PageResponse.class))),
            @ApiResponse(responseCode = "403", description = "Доступ запрещен",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class)))
    })
    @GetMapping
    PageResponse<TodoDto> getAllTodos(@Parameter(description = "Лимит записей") @RequestParam(defaultValue = "10") int limit,
                                      @Parameter(description = "Смещение") @RequestParam(defaultValue = "0") int offset);

    @Operation(summary = "Получить задачи текущего пользователя", description = "Получение задач текущего пользователя с пагинацией")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список задач успешно получен",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = PageResponse.class))),
            @ApiResponse(responseCode = "401", description = "Не авторизован",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class)))
    })
    @GetMapping("/current-user")
    PageResponse<TodoDto> getCurrentUserTodos(@AuthenticationPrincipal UserDetails userDetails,
                                              @Parameter(description = "Лимит записей") @RequestParam(defaultValue = "10") int limit,
                                              @Parameter(description = "Смещение") @RequestParam(defaultValue = "0") int offset);

    @Operation(summary = "Создать задачу для текущего пользователя", description = "Создание задачи и привязка к текущему пользователю")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Задача успешно создана",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = TodoDto.class))),
            @ApiResponse(responseCode = "401", description = "Не авторизован",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class))),
            @ApiResponse(responseCode = "400", description = "Неверный формат запроса",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class)))
    })
    @PostMapping("/current-user")
    TodoDto createTodoForCurrentUser(@RequestBody TodoCreateDto dto, @AuthenticationPrincipal UserDetails userDetails);

    @Operation(summary = "Назначить задачу пользователю", description = "Привязка задачи к пользователю (только для ADMIN)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Задача успешно назначена"),
            @ApiResponse(responseCode = "403", description = "Доступ запрещен",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class))),
            @ApiResponse(responseCode = "400", description = "Неверные параметры",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class))),
            @ApiResponse(responseCode = "404", description = "Задача или пользователь не найдены",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class)))
    })
    @PostMapping("/{todoId}/assign/{username}")
    void assignTodoToUser(@Parameter(description = "ID задачи") @PathVariable String todoId,
                          @Parameter(description = "Имя пользователя") @PathVariable String username);

    @Operation(summary = "Удалить задачу текущего пользователя", description = "Удаление задачи из списка задач текущего пользователя")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Задача успешно удалена",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Boolean.class))),
            @ApiResponse(responseCode = "401", description = "Не авторизован",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class))),
            @ApiResponse(responseCode = "404", description = "Задача не найдена",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class)))
    })
    @DeleteMapping("/current-user/{todoName}")
    boolean removeTodoFromCurrentUser(@AuthenticationPrincipal UserDetails userDetails,
                                      @Parameter(description = "Название задачи") @PathVariable String todoName);

    @Operation(summary = "Обновить статус задачи", description = "Обновление статуса задачи текущего пользователя")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Статус успешно обновлен",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Boolean.class))),
            @ApiResponse(responseCode = "401", description = "Не авторизован",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class))),
            @ApiResponse(responseCode = "400", description = "Неверные параметры",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class))),
            @ApiResponse(responseCode = "404", description = "Задача не найдена",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class)))
    })
    @PatchMapping("/current-user/{title}/status")
    boolean updateTodoStatus(@AuthenticationPrincipal UserDetails userDetails,
                             @Parameter(description = "Статус задачи") @RequestParam Status status,
                             @Parameter(description = "Название задачи") @PathVariable String title);

    @Operation(summary = "Удалить задачу по ID", description = "Удаление задачи по ID (только для ADMIN)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Задача успешно удалена"),
            @ApiResponse(responseCode = "403", description = "Доступ запрещен",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class))),
            @ApiResponse(responseCode = "404", description = "Задача не найдена",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class)))
    })
    @DeleteMapping("/{id}")
    void deleteTodo(@Parameter(description = "ID задачи") @PathVariable Long id);
}