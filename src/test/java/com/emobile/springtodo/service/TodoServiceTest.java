package com.emobile.springtodo.service;
/// /

import com.emobile.springtodo.exception.TodoException;
import com.emobile.springtodo.model.Todo;
import com.emobile.springtodo.model.TodoPriority;
import com.emobile.springtodo.model.TodoStatus;
import com.emobile.springtodo.repository.JdbcTodoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.util.Collections;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DisplayName("Testing the functions of ToDoService")
class TodoServiceTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(DockerImageName.parse("postgres:12.3"));

    @MockBean
    JdbcTodoRepository jdbcToDoRepository;

    @Autowired
    ToDoService toDoService;


    @Test
    void connectionEstablished() {
        assertThat(postgres.isCreated()).isTrue();
        assertThat(postgres.isRunning()).isTrue();
    }


    @Test
    @DisplayName("Testing createTodo without exception")
    public void whenCreateTodoWithoutExceptionTest() {

        Todo todo = new Todo();

        todo.setToDoTitle("ToDo");

        todo.setDescription("Description");

        todo.setToDoStatus(TodoStatus.PENDING);

        todo.setToDoPriority(TodoPriority.HIGH);

        doNothing().when(jdbcToDoRepository).saveToDo(todo);

        assertDoesNotThrow(
                () -> toDoService.createTodo(todo));
    }

    @Test
    @DisplayName("Testing throw exception if createTodo is null")
    public void throwExceptionIfCreateTodoIsNullTest() {

        Todo todo = new Todo();

        todo.setToDoTitle("ToDo");

        todo.setDescription("Description");

        doThrow(new TodoException("Please make sure description,title,priority are not empty")).when(jdbcToDoRepository).saveToDo(todo);

        Exception todoException = assertThrows(TodoException.class, () -> toDoService.createTodo(todo));

        assertEquals("Please make sure description,title,priority are not empty", todoException.getMessage());
    }

    @Test
    @DisplayName("Testing throw exception if CreateTodo is setting status to complete or in progress")
    public void throwException_IfCreateTodoIsSettingStatusToCompleteOrInProgressTest() {

        Todo todo = new Todo();

        todo.setToDoTitle("ToDo");

        todo.setDescription("Description");

        todo.setToDoStatus(TodoStatus.COMPLETED);

        doThrow(new TodoException("You are allowed not set status to 'COMPLETED' or 'IN_PROGRESS' this parameters are set by the performer using 'updateToDoById' function to inform the admin about his/her progress and 'PENDING' is set by default")).when(jdbcToDoRepository).saveToDo(todo);

        Exception todoException = assertThrows(TodoException.class, () -> toDoService.createTodo(todo));

        assertEquals("You are allowed not set status to 'COMPLETED' or 'IN_PROGRESS' this parameters are set by the performer using 'updateToDoById' function to inform the admin about his/her progress and 'PENDING' is set by default", todoException.getMessage());
    }

    @Test
    @DisplayName("Testing when UpdateToDoById dont throw exception")
    public void whenUpdateToDoByIdDontThrowExceptionTest() {

        Todo toDo = new Todo();

        toDo.setToDoPriority(TodoPriority.HIGH);

        toDo.setToDoStatus(TodoStatus.COMPLETED);

        doNothing().when(jdbcToDoRepository).updateToDoById(toDo, 1L);

        assertDoesNotThrow(
                () -> toDoService.updateToDoById(toDo, 1L));
    }

    @Test
    @DisplayName("Testing throw exception if updateToDoById is resetting status to pending")
    public void throwExceptionIfUpdateToDoByIdIsResettingStatusToPendingTest() {

        Todo toDo = new Todo();

        toDo.setToDoPriority(TodoPriority.HIGH);

        toDo.setToDoStatus(TodoStatus.PENDING);

        doThrow(new TodoException("If todo is incomplete you can set status to IN_PROGRESS")).when(jdbcToDoRepository).updateToDoById(toDo, 1L);

        Exception todoException = assertThrows(TodoException.class, () -> toDoService.updateToDoById(toDo, 1L));

        assertEquals("If todo is incomplete you can set status to IN_PROGRESS", todoException.getMessage());
    }


    @Test
    @DisplayName("Testing throw exception if UpdateToDoById is resetting the same status")
    public void throwExceptionIfUpdateToDoByIdIsResettingTheSameStatusTest() {

        Todo toDo = new Todo();

        toDo.setToDoPriority(TodoPriority.HIGH);

        toDo.setToDoStatus(TodoStatus.COMPLETED);

        doThrow(new TodoException("Status already set to COMPLETED")).when(jdbcToDoRepository).updateToDoById(toDo, 1L);
        Exception todoException = assertThrows(TodoException.class, () -> toDoService.updateToDoById(toDo, 1L));
        assertEquals("Status already set to COMPLETED", todoException.getMessage());
    }


    @Test
    @DisplayName("Testing findAllToDoBy is filtering successfully")
    public void findAllToDoByFilterTest() {

        Todo todo = new Todo();

        todo.setToDoTitle("ToDo");

        todo.setDescription("Description");

        todo.setToDoStatus(TodoStatus.PENDING);

        todo.setToDoPriority(TodoPriority.HIGH);

        Pageable pageable = PageRequest.of(0, 1);

        Page<Todo> page = new PageImpl<>(Collections.singletonList(todo), pageable, 1);

        when(jdbcToDoRepository.findAllToDoByFilter(todo, pageable)).thenReturn(page);

        assertEquals(toDoService.findAllToDoByFilter(todo, pageable), page);
    }

    @Test
    @DisplayName("Testing deleteById without exception if id exists")
    public void deleteByIdWithoutExceptionIfIdExistsTest() {

        Todo todo = new Todo();

        todo.setId(1L);

        todo.setToDoTitle("ToDo");

        todo.setDescription("Description");

        todo.setToDoStatus(TodoStatus.PENDING);

        todo.setToDoPriority(TodoPriority.HIGH);

        doNothing().when(jdbcToDoRepository).deleteById(1L);

        assertDoesNotThrow(
                () -> toDoService.deleteById(1L));
    }

    @Test
    @DisplayName("Testing throwException if deleteById is deleting a nonExisted id")
    public void throwException_if_deleteById_is_deleting_a_nonExisted_id_test() {

        Todo toDo = new Todo();

        toDo.setId(1L);

        toDo.setToDoTitle("ToDo");

        toDo.setDescription("Description");

        toDo.setToDoStatus(TodoStatus.PENDING);

        toDo.setToDoPriority(TodoPriority.HIGH);

        doThrow(new TodoException("todo by id " + 1L + " doesn't exist or has been deleted")).when(jdbcToDoRepository).updateToDoById(toDo, 1L);

        Exception todoException = assertThrows(TodoException.class, () -> toDoService.updateToDoById(toDo, 1L));

        assertEquals("todo by id " + 1L + " doesn't exist or has been deleted", todoException.getMessage());
    }

}




