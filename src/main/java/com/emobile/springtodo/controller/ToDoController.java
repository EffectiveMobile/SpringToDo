package com.emobile.springtodo.controller;

import com.emobile.springtodo.dto.request.ToDoRequestDto;
import com.emobile.springtodo.dto.response.DeleteResponseDto;
import com.emobile.springtodo.dto.response.ToDoResponseDto;
import com.emobile.springtodo.service.ToDoService;
import com.emobile.springtodo.swagger.IToDoController;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/todos")
@RequiredArgsConstructor
@Validated
public class ToDoController implements IToDoController {
    private final ToDoService toDoService;

    @PostMapping
    public ToDoResponseDto save(@RequestBody @Validated ToDoRequestDto requestDto) {
        return toDoService.save(requestDto);
    }

    @GetMapping("/{id}")
    public ToDoResponseDto findById(@PathVariable UUID id) {
        return toDoService.findById(id);
    }


    @PutMapping("/{id}")
    public ToDoResponseDto update(@RequestBody @Validated ToDoRequestDto requestDto,
                                  @PathVariable UUID id) {
        return toDoService.update(requestDto, id);
    }

    @DeleteMapping("/{id}")
    public DeleteResponseDto delete(@PathVariable UUID id) {
        return toDoService.delete(id);
    }

    @GetMapping
    public List<ToDoResponseDto> findAll(@RequestParam @Positive int limit,
                                         @RequestParam @PositiveOrZero int offset) {
        return toDoService.findAll(limit, offset);
    }

}
