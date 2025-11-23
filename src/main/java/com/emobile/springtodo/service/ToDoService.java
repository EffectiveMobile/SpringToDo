package com.emobile.springtodo.service;

import com.emobile.springtodo.model.Todo;
import com.emobile.springtodo.repository.JdbcTodoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
@RequiredArgsConstructor
public class ToDoService {


    private final JdbcTodoRepository jdbcToDoRepository;



    @CacheEvict(value = "todo", allEntries = true)
    public void createTodo(Todo toDo) {

        jdbcToDoRepository.saveToDo(toDo);

    }

    @CacheEvict(value = "todo", key = "{#id,#toDo.toDoStatus != null ? #toDo.toDoStatus.name() : 'NULL'}")
    public void updateToDoById(Todo toDo, Long id) {
        jdbcToDoRepository.updateToDoById(toDo, id);
    }

    @Cacheable(value = "todo", key = "{#toDo.toDoPriority != null ? #toDo.toDoPriority.name() : 'NULL',#toDo.toDoStatus != null ? #toDo.toDoStatus.name() : 'NULL',#pageable.pageNumber,#pageable.pageSize,#pageable.sort != null ? #pageable.sort.toString() : 'NOSORT' }")
    public Page<Todo> findAllToDoByFilter(Todo toDo, Pageable pageable) {
        return jdbcToDoRepository.findAllToDoByFilter(toDo, pageable);
    }

    public List<Todo> findAllToDo() {
        return jdbcToDoRepository.findAllToDo();
    }

    @CacheEvict(value = "todo", key = "#id")
    public void deleteById(Long id) {
        jdbcToDoRepository.deleteById(id);
    }


    @CacheEvict(value = "todo", allEntries = true)
    public void deleteAll() {
        jdbcToDoRepository.deleteAllToDo();
    }


}

