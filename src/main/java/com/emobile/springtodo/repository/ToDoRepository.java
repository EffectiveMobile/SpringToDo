package com.emobile.springtodo.repository;

import com.emobile.springtodo.entity.ToDo;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ToDoRepository extends JpaRepository<ToDo, UUID> {

    List<ToDo> findAllBy(Pageable pageable);

    int countByDone(boolean done);
}
