package com.emobile.springtodo.service;

import com.emobile.springtodo.dto.PageResponse;
import com.emobile.springtodo.dto.TodoCreateDto;
import com.emobile.springtodo.dto.TodoDto;
import com.emobile.springtodo.enums.Status;
import com.emobile.springtodo.exception.TodoIsPresentException;
import com.emobile.springtodo.exception.TodoNotFoundException;
import com.emobile.springtodo.mapper.TodoMapper;
import com.emobile.springtodo.model.Todo;
import com.emobile.springtodo.repository.TodoRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Тесты для TodoService")
class TodoServiceTest {

    @InjectMocks
    private TodoService todoService;

    @Mock
    private TodoRepository todoRepository;

    @Mock
    private TodoMapper todoMapper;

    @Mock
    private MeterRegistry meterRegistry;

    private Counter todoCreatedCounter;
    private Counter todoDeletedCounter;

    @BeforeEach
    void setUp() {
        todoCreatedCounter = mock(Counter.class);
        todoDeletedCounter = mock(Counter.class);

        try (MockedStatic<Counter> counterStatic = mockStatic(Counter.class)) {
            Counter.Builder createdCounterBuilder = mock(Counter.Builder.class);
            Counter.Builder deletedCounterBuilder = mock(Counter.Builder.class);

            counterStatic.when(() -> Counter.builder("todo.created.total"))
                    .thenReturn(createdCounterBuilder);
            when(createdCounterBuilder.description(anyString())).thenReturn(createdCounterBuilder);
            when(createdCounterBuilder.register(meterRegistry)).thenReturn(todoCreatedCounter);

            counterStatic.when(() -> Counter.builder("todo.deleted.total"))
                    .thenReturn(deletedCounterBuilder);
            when(deletedCounterBuilder.description(anyString())).thenReturn(deletedCounterBuilder);
            when(deletedCounterBuilder.register(meterRegistry)).thenReturn(todoDeletedCounter);

            todoService = new TodoService(todoRepository, todoMapper, meterRegistry);
            todoService.initMetrics();
        }
    }

    @Test
    @DisplayName("Должен успешно создать новую задачу")
    void add_ShouldCreateTodo_WhenTodoDoesNotExist() {
        TodoCreateDto createDto = new TodoCreateDto("Test Todo", "Description");
        Todo todo = Todo.builder()
                .id(1L)
                .title("Test Todo")
                .description("Description")
                .status(Status.CREATED)
                .build();
        TodoDto todoDto = TodoDto.builder()
                .title("Test Todo")
                .description("Description")
                .status(Status.CREATED)
                .build();

        when(todoRepository.create(any(TodoCreateDto.class))).thenReturn(Optional.of(todo));
        when(todoMapper.toDto(todo)).thenReturn(todoDto);

        TodoDto result = todoService.add(createDto);

        assertNotNull(result);
        assertEquals("Test Todo", result.getTitle());
        assertEquals("Description", result.getDescription());
        assertEquals(Status.CREATED, result.getStatus());
        verify(todoRepository, times(1)).create(any(TodoCreateDto.class));
        verify(todoMapper, times(1)).toDto(todo);
        verify(todoCreatedCounter, times(1)).increment();
    }

    @Test
    @DisplayName("Должен выбросить TodoIsPresentException при попытке создать существующую задачу")
    void add_ShouldThrowTodoIsPresentException_WhenTodoExists() {
        TodoCreateDto createDto = new TodoCreateDto("Test Todo", "Description");

        when(todoRepository.create(any(TodoCreateDto.class))).thenReturn(Optional.empty());

        TodoIsPresentException exception = assertThrows(TodoIsPresentException.class,
                () -> todoService.add(createDto));

        assertEquals("Test Todo is already present", exception.getMessage());
        verify(todoRepository, times(1)).create(any(TodoCreateDto.class));
        verify(todoCreatedCounter, never()).increment();
    }

    @Test
    @DisplayName("Должен добавить задачу пользователю")
    void addTodoUser_ShouldAddTodoToUser() {
        String todoTitle = "Test Todo";
        String userName = "testuser";

        todoService.addTodoUser(todoTitle, userName);

        verify(todoRepository, times(1)).addTodoToUser(todoTitle, userName);
    }

    @Test
    @DisplayName("Должен вернуть список всех задач с пагинацией")
    void getAll_ShouldReturnListOfTodos() {
        int limit = 10;
        int offset = 0;
        int total = 1;
        Todo todo = Todo.builder()
                .id(1L)
                .title("Test Todo")
                .description("Description")
                .status(Status.CREATED)
                .build();
        TodoDto todoDto = TodoDto.builder()
                .title("Test Todo")
                .description("Description")
                .status(Status.CREATED)
                .build();
        List<Todo> todos = List.of(todo);

        when(todoRepository.findAll(limit, offset)).thenReturn(todos);
        when(todoRepository.countAllTodos()).thenReturn(total);
        when(todoMapper.toDto(todo)).thenReturn(todoDto);

        PageResponse<TodoDto> result = todoService.getAll(limit, offset);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals("Test Todo", result.getContent().getFirst().getTitle());
        assertEquals(total, result.getTotal());
        assertEquals(limit, result.getLimit());
        assertEquals(offset, result.getOffset());
        assertEquals(0, result.getCurrentPage());
        assertEquals(1, result.getTotalPages());
        verify(todoRepository, times(1)).findAll(limit, offset);
        verify(todoRepository, times(1)).countAllTodos();
        verify(todoMapper, times(1)).toDto(todo);
    }

    @Test
    @DisplayName("Должен вернуть список задач пользователя с пагинацией")
    void getTodoByUserName_ShouldReturnUserTodos() {
        String userName = "testuser";
        int limit = 10;
        int offset = 0;
        int total = 1;
        Todo todo = Todo.builder()
                .id(1L)
                .title("Test Todo")
                .description("Description")
                .status(Status.CREATED)
                .build();
        TodoDto todoDto = TodoDto.builder()
                .title("Test Todo")
                .description("Description")
                .status(Status.CREATED)
                .build();
        List<Todo> todos = List.of(todo);

        when(todoRepository.findTodosByUserName(userName, limit, offset)).thenReturn(todos);
        when(todoRepository.countTodosByUserName(userName)).thenReturn(total);
        when(todoMapper.toDto(todo)).thenReturn(todoDto);

        PageResponse<TodoDto> result = todoService.getTodoByUserName(userName, limit, offset);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals("Test Todo", result.getContent().getFirst().getTitle());
        assertEquals(total, result.getTotal());
        assertEquals(limit, result.getLimit());
        assertEquals(offset, result.getOffset());
        assertEquals(0, result.getCurrentPage());
        assertEquals(1, result.getTotalPages());
        verify(todoRepository, times(1)).findTodosByUserName(userName, limit, offset);
        verify(todoRepository, times(1)).countTodosByUserName(userName);
        verify(todoMapper, times(1)).toDto(todo);
    }

    @Test
    @DisplayName("Должен успешно удалить задачу у пользователя")
    void removeTodoFromUser_ShouldRemoveTodoFromUser() {
        String username = "testuser";
        String title = "Test Todo";

        when(todoRepository.deleteTodoFromUserByUsername(username, title)).thenReturn(1);

        boolean result = todoService.removeTodoFromUser(username, title);

        assertTrue(result);
        verify(todoRepository, times(1)).deleteTodoFromUserByUsername(username, title);
    }

    @Test
    @DisplayName("Должен выбросить TodoNotFoundException при попытке удалить несуществующую задачу у пользователя")
    void removeTodoFromUser_ShouldThrowTodoNotFoundException_WhenTodoNotFound() {
        String username = "testuser";
        String title = "Nonexistent Todo";

        when(todoRepository.deleteTodoFromUserByUsername(username, title)).thenReturn(0);

        TodoNotFoundException exception = assertThrows(TodoNotFoundException.class,
                () -> todoService.removeTodoFromUser(username, title));

        assertEquals("Nonexistent Todo not found", exception.getMessage());
        verify(todoRepository, times(1)).deleteTodoFromUserByUsername(username, title);
    }

    @Test
    @DisplayName("Должен успешно обновить статус задачи пользователя")
    void updateStatusTodoCurrentUser_ShouldUpdateStatus() {
        String username = "testuser";
        Status status = Status.IN_PROGRESS;
        String title = "Test Todo";

        when(todoRepository.updateStatus(username, status, title)).thenReturn(1);

        boolean result = todoService.updateStatusTodoCurrentUser(username, status, title);

        assertTrue(result);
        verify(todoRepository, times(1)).updateStatus(username, status, title);
    }

    @Test
    @DisplayName("Должен выбросить TodoNotFoundException при попытке обновить статус несуществующей задачи")
    void updateStatusTodoCurrentUser_ShouldThrowTodoNotFoundException_WhenTodoNotFound() {
        String username = "testuser";
        Status status = Status.IN_PROGRESS;
        String title = "Nonexistent Todo";

        when(todoRepository.updateStatus(username, status, title)).thenReturn(0);

        TodoNotFoundException exception = assertThrows(TodoNotFoundException.class,
                () -> todoService.updateStatusTodoCurrentUser(username, status, title));

        assertEquals("Nonexistent Todo not found", exception.getMessage());
        verify(todoRepository, times(1)).updateStatus(username, status, title);
    }

    @Test
    @DisplayName("Должен успешно удалить задачу по ID")
    void delete_ShouldDeleteTodo() {
        Long id = 1L;

        todoService.delete(id);

        verify(todoRepository, times(1)).deleteTodoById(id);
        verify(todoDeletedCounter, times(1)).increment();
    }

    @Test
    @DisplayName("Должен вернуть пустой список при отсутствии задач")
    void getAll_ShouldReturnEmptyList_WhenNoTodosExist() {
        int limit = 10;
        int offset = 0;
        int total = 0;

        when(todoRepository.findAll(limit, offset)).thenReturn(List.of());
        when(todoRepository.countAllTodos()).thenReturn(total);

        PageResponse<TodoDto> result = todoService.getAll(limit, offset);

        assertNotNull(result);
        assertTrue(result.getContent().isEmpty());
        assertEquals(total, result.getTotal());
        assertEquals(limit, result.getLimit());
        assertEquals(offset, result.getOffset());
        assertEquals(0, result.getCurrentPage());
        assertEquals(0, result.getTotalPages());
        verify(todoRepository, times(1)).findAll(limit, offset);
        verify(todoRepository, times(1)).countAllTodos();
    }

    @Test
    @DisplayName("Должен вернуть пустой список при отсутствии задач у пользователя")
    void getTodoByUserName_ShouldReturnEmptyList_WhenNoUserTodosExist() {
        String userName = "testuser";
        int limit = 10;
        int offset = 0;
        int total = 0;

        when(todoRepository.findTodosByUserName(userName, limit, offset)).thenReturn(List.of());
        when(todoRepository.countTodosByUserName(userName)).thenReturn(total);

        PageResponse<TodoDto> result = todoService.getTodoByUserName(userName, limit, offset);

        assertNotNull(result);
        assertTrue(result.getContent().isEmpty());
        assertEquals(total, result.getTotal());
        assertEquals(limit, result.getLimit());
        assertEquals(offset, result.getOffset());
        assertEquals(0, result.getCurrentPage());
        assertEquals(0, result.getTotalPages());
        verify(todoRepository, times(1)).findTodosByUserName(userName, limit, offset);
        verify(todoRepository, times(1)).countTodosByUserName(userName);
    }
}