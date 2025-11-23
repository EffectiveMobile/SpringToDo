package com.emobile.springtodo.repository;

import com.emobile.springtodo.exception.TodoException;
import com.emobile.springtodo.model.Todo;
import com.emobile.springtodo.model.TodoPriority;
import com.emobile.springtodo.model.TodoStatus;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.util.Objects;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@JdbcTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DisplayName("Testing the functions of JdbcToDoRepository")
class JdbcTodoRepositoryTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(DockerImageName.parse("postgres:12.3"));

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private JdbcTodoRepository jdbcToDoRepository;

    private MeterRegistry meterRegistry;

    @BeforeEach
    void setUp() {
        this.meterRegistry = new SimpleMeterRegistry();
        this.jdbcToDoRepository = new JdbcTodoRepository(jdbcTemplate, meterRegistry);
    }

    @Test
    void connectionEstablished() {
        assertThat(postgres.isCreated()).isTrue();
        assertThat(postgres.isRunning()).isTrue();
    }

    @Test
    @DisplayName("Testing saveToDo without exception if not null")
    public void saveToDoWithoutExceptionIfNotNullTest() {

        Todo todo = new Todo();

        todo.setToDoTitle("ToDo");

        todo.setDescription("Description");

        todo.setToDoPriority(TodoPriority.HIGH);

        jdbcToDoRepository.saveToDo(todo);

        assertEquals("Description", todo.getDescription());

        assertDoesNotThrow(() -> jdbcToDoRepository.saveToDo(todo));
    }

    @Test
    @DisplayName("Testing saveToDo fails when setting status to completed or in progress")
    public void saveToDoFailsWhenSettingStatusToCompletedOrInProgressTest() {

        Todo todo = new Todo();

        todo.setToDoTitle("ToDo");

        todo.setDescription("Description");

        todo.setToDoStatus(TodoStatus.COMPLETED);

        todo.setToDoPriority(TodoPriority.HIGH);

        assertThrows(TodoException.class, () -> jdbcToDoRepository.saveToDo(todo));
    }


    @Test
    @Sql(statements = {
            "TRUNCATE TABLE todo RESTART IDENTITY",
            "INSERT INTO todo (id,todo_title,description,todo_priority,todo_status) VALUES(1,'JAVA_DEVELOPER','CREATING APP','HIGH','PENDING')",
    }, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @DisplayName("Testing updateToDoById metric is incremented for status complete")
    public void updateToDoByIdIncrementForCompleteTest() {

        Todo todo = new Todo();

        todo.setToDoTitle("ToDo");

        todo.setDescription("Description");

        todo.setToDoStatus(TodoStatus.COMPLETED);

        jdbcToDoRepository.updateToDoById(todo, 1L);

        assertEquals(1, Objects.requireNonNull(meterRegistry.find("Completed tasks").gauge()).value());
    }

    @Test
    @Sql(statements = {
            "TRUNCATE TABLE todo RESTART IDENTITY",
            "INSERT INTO todo (id,todo_title,description,todo_priority,todo_status) VALUES(1,'JAVA_DEVELOPER','CREATING APP','HIGH','COMPLETED')",
    }, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @DisplayName("Testing updateToDoById metric is decremented if status is changed from complete to in progress")
    public void updateToDoByIdDecrementWhenChangingFromCompleteToInProgressTest() {

        Todo toDo = new Todo();

        toDo.setToDoTitle("ToDo");

        toDo.setDescription("Description");

        toDo.setToDoStatus(TodoStatus.IN_PROGRESS);

        assertEquals(0, Objects.requireNonNull(meterRegistry.find("Completed tasks").gauge()).value());

        assertDoesNotThrow(() -> jdbcToDoRepository.updateToDoById(toDo, 1L));
    }


    @Test
    @Sql(statements = {
            "TRUNCATE TABLE todo RESTART IDENTITY",
            "INSERT INTO todo (id,todo_title,description,todo_priority,todo_status) VALUES(1,'JAVA_DEVELOPER','CREATING APP','HIGH','COMPLETED')",
    }, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @DisplayName("Testing updateToDoById should fails if it's setting the same status")
    public void updateToDoById_fails_if_status_is_resetting_to_the_similar_status_test() {

        Todo toDo = new Todo();

        toDo.setToDoTitle("ToDo");

        toDo.setDescription("Description");

        toDo.setToDoStatus(TodoStatus.COMPLETED);

        assertEquals(0, Objects.requireNonNull(meterRegistry.find("Completed tasks").gauge()).value());

        assertThrows(TodoException.class, () -> jdbcToDoRepository.updateToDoById(toDo, 1L));
    }


    @Test
    @Sql(statements = {
            "TRUNCATE TABLE todo RESTART IDENTITY",
            "INSERT INTO todo (id,todo_title,description,todo_priority,todo_status) VALUES(1,'JAVA_DEVELOPER','CREATING APP','HIGH','COMPLETED')",
    }, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @DisplayName("Testing updateToDoById fails if id does not exists")
    public void updateToDoById_fails_if_id_does_not_exists_test() {

        Todo toDo = new Todo();

        toDo.setToDoTitle("ToDo");

        toDo.setDescription("Description");

        toDo.setToDoStatus(TodoStatus.COMPLETED);

        assertEquals(0, Objects.requireNonNull(meterRegistry.find("Completed tasks").gauge()).value());

        assertThrows(TodoException.class, () -> jdbcToDoRepository.updateToDoById(toDo, 2L));
    }

    @Test
    @DisplayName("Testing findAllToDo fails if data does not exists")
    public void findAllToDo_fails_if_data_does_not_exists_test() {
        assertThrows(TodoException.class, () -> jdbcToDoRepository.findAllToDo());
    }


    @Test
    @Sql(statements = {
            "TRUNCATE TABLE todo RESTART IDENTITY",
            "INSERT INTO todo (id,todo_title,description,todo_priority,todo_status) VALUES(1,'JAVA_DEVELOPER','CREATING APP','HIGH','COMPLETED')",
    }, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @DisplayName("Testing findAllToDo")
    public void findAllToDo_succeeds_test() {
        assertDoesNotThrow(() -> jdbcToDoRepository.findAllToDo());
    }


    @Test
    @Sql(statements = {
            "TRUNCATE TABLE todo RESTART IDENTITY",},
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @DisplayName("Testing findAllToDoByFilter")
    public void findAllToDoByFilterTest() {

        Todo todo = new Todo();

        todo.setToDoTitle("ToDo");

        todo.setDescription("Description");

        todo.setToDoPriority(TodoPriority.HIGH);

        jdbcToDoRepository.saveToDo(todo);

        Pageable pageable = PageRequest.of(0, 1);

        Page<Todo> page = jdbcToDoRepository.findAllToDoByFilter(todo, pageable);

        assertEquals(1, page.getTotalElements());
    }


    @Test
    @Sql(statements = {
            "TRUNCATE TABLE todo RESTART IDENTITY",
            "INSERT INTO todo (id,todo_title,description,todo_priority,todo_status) VALUES(1,'JAVA_DEVELOPER','CREATING APP','HIGH','PENDING')",
    }, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @DisplayName("Testing deleteById metric is decremented if task with complete status is removed")
    public void deleteById_and_decrement_if_todo_with_status_complete_is_removed_test() {

        Todo todo = new Todo();

        todo.setToDoTitle("ToDo");

        todo.setDescription("Description");

        todo.setToDoPriority(TodoPriority.HIGH);

        todo.setToDoStatus(TodoStatus.COMPLETED);

        jdbcToDoRepository.updateToDoById(todo, 1L);

        assertEquals(1, Objects.requireNonNull(meterRegistry.find("Completed tasks").gauge()).value());

        assertDoesNotThrow(() -> jdbcToDoRepository.deleteById(1L));

        assertEquals(0, Objects.requireNonNull(meterRegistry.find("Completed tasks").gauge()).value());

    }

    @Test
    @DisplayName("Testing deleteById fails if no id exists")
    public void deleteById_throws_exception_if_no_Id_exists_test() {
        assertThrows(TodoException.class,() -> jdbcToDoRepository.deleteById(1L));
    }

    @Test
    @Sql(statements = "TRUNCATE todo")
    @DisplayName("Testing deleteAllTest")
    public void deleteAllTest()
    {
        assertDoesNotThrow(() -> jdbcToDoRepository.deleteAllToDo());
    }


}