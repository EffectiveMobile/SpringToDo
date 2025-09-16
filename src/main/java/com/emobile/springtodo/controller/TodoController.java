package com.emobile.springtodo.controller;

import com.emobile.springtodo.controller.openApi.TodoApi;
import com.emobile.springtodo.dto.TodoCreateDto;
import com.emobile.springtodo.dto.TodoDto;
import com.emobile.springtodo.dto.PageResponse;
import com.emobile.springtodo.enums.Status;
import com.emobile.springtodo.service.TodoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/todos")
@RequiredArgsConstructor
@RestController
public class TodoController implements TodoApi {

    private final TodoService service;

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public TodoDto createTodo(@Valid @RequestBody TodoCreateDto dto) {
        return service.add(dto);
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public PageResponse<TodoDto> getAllTodos(@RequestParam(defaultValue = "10") int limit,
                                             @RequestParam(defaultValue = "0") int offset) {
        return service.getAll(limit, offset);
    }

    @Override
    @GetMapping("/current-user")
    public PageResponse<TodoDto> getCurrentUserTodos(@AuthenticationPrincipal UserDetails userDetails,
                                                     @RequestParam(defaultValue = "10") int limit,
                                                     @RequestParam(defaultValue = "0") int offset) {
        return service.getTodoByUserName(userDetails.getUsername(), limit, offset);
    }

    @Override
    @PostMapping("/current-user")
    public TodoDto createTodoForCurrentUser(@Valid @RequestBody TodoCreateDto dto,
                                            @AuthenticationPrincipal UserDetails userDetails) {
        TodoDto createdTodo = service.add(dto);
        service.addTodoUser(createdTodo.getTitle(), userDetails.getUsername());
        return createdTodo;
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{todoId}/assign/{username}")
    public void assignTodoToUser(@PathVariable String todoId, @PathVariable String username) {
        service.addTodoUser(todoId, username);
    }

    @Override
    @DeleteMapping("/current-user/{todoName}")
    public boolean removeTodoFromCurrentUser(@AuthenticationPrincipal UserDetails userDetails,
                                             @PathVariable String todoName) {
        return service.removeTodoFromUser(userDetails.getUsername(), todoName);
    }

    @Override
    @PatchMapping("/current-user/{title}/status")
    public boolean updateTodoStatus(@AuthenticationPrincipal UserDetails userDetails,
                                    @RequestParam Status status,
                                    @PathVariable String title) {
        return service.updateStatusTodoCurrentUser(userDetails.getUsername(), status, title);
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public void deleteTodo(@PathVariable Long id) {
        service.delete(id);
    }
}