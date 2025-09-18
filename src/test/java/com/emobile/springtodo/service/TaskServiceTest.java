package com.emobile.springtodo.service;

import com.emobile.springtodo.dto.request.TaskRequest;
import com.emobile.springtodo.dto.request.TaskUpdateRequest;
import com.emobile.springtodo.dto.response.TaskResponse;
import com.emobile.springtodo.entity.Task;
import com.emobile.springtodo.mapper.TaskMapper;
import com.emobile.springtodo.repository.TaskRepositoryHibernate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TaskServiceTest {

    @InjectMocks
    private TaskService service;
    @Mock
    private TaskRepositoryHibernate taskRepositoryHibernate;
    @Spy
    private TaskMapper mapper = Mappers.getMapper(TaskMapper.class);

    private Clock fixedTime = Clock.fixed(Instant.ofEpochSecond(1), ZoneId.systemDefault());
    private LocalDateTime now = LocalDateTime.now(fixedTime);

    @Test
    @DisplayName("Создание задачи")
    void createTaskTest() {
        Long taskId = 1L;
        TaskRequest request = new TaskRequest();
        request.setTitle("title");
        request.setDescription("description");
        request.setCompleted(false);

        Task task = new Task(1L, "title", "description", false, now);
        when(mapper.toEntity(request)).thenReturn(task);
        when(taskRepositoryHibernate.save(any(Task.class))).thenReturn(task);

        TaskResponse response = service.createTask(request);

        assertEquals(response.getId(), task.getId());
        assertEquals(response.getTitle(), task.getTitle());
        assertEquals(response.getDescription(), task.getDescription());
        assertEquals(response.isCompleted(), task.isCompleted());

        verify(taskRepositoryHibernate, times(1)).save(any(Task.class));
    }

    @Test
    @DisplayName("Обновление задачи по id")
    void updateTaskTest() {
        Long taskId = 1L;
        Task actualTask = new Task(1L, "title", "description", false, now);
        Task updateTask = new Task(1L, "newTitle", "newDescription", true, now);
        TaskUpdateRequest request = TaskUpdateRequest.builder()
                .title("newTitle").description("newDescription").completed(true).build();
        when(taskRepositoryHibernate.findById(taskId)).thenReturn(Optional.of(actualTask));
        when(taskRepositoryHibernate.save(any(Task.class))).thenReturn(updateTask);

        TaskResponse updated = service.update(taskId, request);

        assertEquals(updated.getTitle(), request.getTitle());
        assertEquals(updated.getDescription(), request.getDescription());
        assertTrue(updated.isCompleted());
        assertEquals(updated.getCompletedAt(), actualTask.getCompletedAt());
        verify(taskRepositoryHibernate, times(1)).findById(taskId);
    }

    @Test
    @DisplayName("Удачение задачи по id")
    void deleteTaskTest() {
        Long taskId = 1L;
        Task task = new Task(1L, "title", "description", false, now);
        when(taskRepositoryHibernate.findById(taskId)).thenReturn(Optional.of(task));

        service.delete(taskId);

        verify(taskRepositoryHibernate, times(1)).findById(taskId);
        verify(taskRepositoryHibernate, times(1)).delete(taskId);
    }

    @Test
    @DisplayName("Получение задач по id")
    void getTaskByIdTest() {
        Long taskId = 1L;
        Task task = new Task(1L, "title", "description", false, now);
        when(taskRepositoryHibernate.findById(taskId)).thenReturn(Optional.of(task));

        TaskResponse result = service.getById(taskId);

        assertEquals(result.getId(), task.getId());
        assertEquals(result.getTitle(), task.getTitle());
        assertEquals(result.getDescription(), task.getDescription());
        assertEquals(result.isCompleted(), task.isCompleted());
        assertEquals(result.getCompletedAt(), task.getCompletedAt());
        verify(taskRepositoryHibernate, times(1)).findById(taskId);
        verify(mapper, times(1)).toResponseDTO(task);
    }

    @Test
    @DisplayName("Постраничное получение задач")
    void getAllTasksTest() {
        int limit = 1, offset = 0;
        TaskResponse response = new TaskResponse(1L, "title", "description", false, now);
        TaskResponse response2 = new TaskResponse(1L, "newTitle", "newDescription", true, now);
        List<TaskResponse> responseList = List.of(response, response2);
        List<Task> taskList = List.of(new Task(1L, "title", "description", false, now),
                new Task(1L, "newTitle", "newDescription", true, now));
        when(taskRepositoryHibernate.findAll(limit, offset)).thenReturn(taskList);
        when(taskRepositoryHibernate.countAllTasks()).thenReturn(2L);

        List<TaskResponse> all = service.getAll(limit, offset).getItems();

        assertEquals(all.size(), responseList.size());
        assertEquals(all.get(0).getId(), responseList.get(0).getId());
        assertEquals(all.get(1).getId(), responseList.get(1).getId());

    }

}
