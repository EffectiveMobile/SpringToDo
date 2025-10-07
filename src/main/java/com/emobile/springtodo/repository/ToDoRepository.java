package com.emobile.springtodo.repository;

import com.emobile.springtodo.entity.ToDo;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ToDoRepository {

    ToDo save(ToDo todo);

    Optional<ToDo> findById(UUID id);

    ToDo update(ToDo todo, UUID id);

    void delete(UUID id);

    List<ToDo> findAll(int limit, int offset);

    int countByDone(boolean done);

    int countAll();

    void deleteAll();
}