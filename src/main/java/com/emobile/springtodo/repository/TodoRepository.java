package com.emobile.springtodo.repository;

import com.emobile.springtodo.dto.TodoCreateDto;
import com.emobile.springtodo.enums.Status;
import com.emobile.springtodo.model.Todo;


import java.util.List;
import java.util.Optional;


public interface TodoRepository {


    List<Todo> findAll(int limit, int offset);

    List<Todo> findTodosByUserName(String userName, int limit, int offset);

    Optional<Todo> create(TodoCreateDto dto);

    void addTodoToUser(String todoTitle, String userName);

    int deleteTodoFromUserByUsername(String username, String todoTitle);

    void deleteTodoById(Long id);

    int updateStatus(String username, Status status, String todoTitle);

    int countAllTodos();

    int countTodosByUserName(String userName);

}
