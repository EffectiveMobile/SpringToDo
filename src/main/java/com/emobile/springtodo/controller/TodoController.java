package com.emobile.springtodo.controller;

import com.emobile.springtodo.controller.openApi.TodoApi;
import com.emobile.springtodo.dto.TodoCreateDto;
import com.emobile.springtodo.dto.TodoDto;
import com.emobile.springtodo.enums.Status;
import com.emobile.springtodo.service.TodoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RequestMapping("/todos")
@RequiredArgsConstructor
@RestController
public class TodoController implements TodoApi {

    private final TodoService service;

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public TodoDto add(@Valid @RequestBody TodoCreateDto dto) {
        return service.add(dto);
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public List<TodoDto> getAllTodos(@RequestParam(defaultValue = "10")
                                     int limit, @RequestParam(defaultValue = "0") int offset) {
        return service.getAll(limit, offset);
    }

    @Override
    @GetMapping("/my")
    public List<TodoDto> getMyTodos(@AuthenticationPrincipal UserDetails userDetails, @RequestParam(defaultValue = "10")
    int limit, @RequestParam(defaultValue = "0") int offset) {
        return service.getTodoByUserName(userDetails.getUsername(), limit, offset);
    }

    @Override
    @PutMapping("/my")
    public void createTodoForCurrentUser(@Valid @RequestBody TodoCreateDto dto, @AuthenticationPrincipal UserDetails userDetails) {
        service.add(dto);
        service.addTodoUser(dto.getTitle(), userDetails.getUsername());
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping
    public void assignTodoToUser(@RequestParam String todoIdTitle, @RequestParam String username) {
        service.addTodoUser(todoIdTitle, username);
    }

    @Override
    @DeleteMapping("/my")
    public boolean removeTodoFromUser(@AuthenticationPrincipal UserDetails userDetails, @RequestParam String todoName) {
        return service.removeTodoFromUser(userDetails.getUsername(), todoName);
    }

    @Override
    @PutMapping("/status")
    public boolean updateStatus(@AuthenticationPrincipal UserDetails userDetails, @RequestParam Status status,
                                @RequestParam String title) {
        return service.updateStatusTodoCurrentUser(userDetails.getUsername(), status, title);
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

}

