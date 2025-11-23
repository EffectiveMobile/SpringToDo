package com.emobile.springtodo.controller;


import com.emobile.springtodo.model.Todo;
import com.emobile.springtodo.service.ToDoService;
import com.emobile.springtodo.swagger.ITodoController;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@CrossOrigin
public class TodoController implements ITodoController {

    private final ToDoService toDoService;


    @Override
    public void addToDo(Todo toDo) {


        toDoService.createTodo(toDo);

    }

    @Override
    public void updateToDoById(Todo todo, Long id) {
        toDoService.updateToDoById(todo, id);
    }


    @Override
    public List<Todo> findAllToDo() {
        return toDoService.findAllToDo();
    }

    @Override
    public ResponseEntity<Page<Todo>> getToDo(Todo toDo, int size, int page) {
        Pageable pageable = PageRequest.of(page, size);
        return new ResponseEntity<>(toDoService.findAllToDoByFilter(toDo, pageable),HttpStatus.OK);
    }


    @Override
    public void deleteToDoById(Long id) {
        toDoService.deleteById(id);
    }

    @Override
    public void deleteAllToDo() {
        toDoService.deleteAll();
    }





}
