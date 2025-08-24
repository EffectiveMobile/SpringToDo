package com.emobile.springtodo.repository;

import com.emobile.springtodo.entity.Tasks;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface TaskRepository extends JpaRepository<Tasks, Long> {

    @Query("SELECT COUNT(t) FROM Tasks t WHERE t.completed = true")
    int countCompleted();
}
