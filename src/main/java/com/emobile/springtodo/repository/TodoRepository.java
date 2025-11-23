package com.emobile.springtodo.repository;

import com.emobile.springtodo.model.Todo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;


public interface TodoRepository {

    void saveToDo(Todo toDo);

    void updateToDoById(Todo toDo, Long toDoId);

    Page<Todo> findAllToDoByFilter(Todo todo, Pageable pageable);

    List<Todo> findAllToDo();

    void deleteById(Long id);

    void deleteAllToDo();


}
