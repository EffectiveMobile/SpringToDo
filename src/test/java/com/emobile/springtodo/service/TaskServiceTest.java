package com.emobile.springtodo.service;

import com.emobile.springtodo.dto.request.TaskRequest;
import com.emobile.springtodo.dto.request.TaskUpdateRequest;
import com.emobile.springtodo.entity.Task;
import com.emobile.springtodo.mapper.TaskMapper;
import com.emobile.springtodo.repository.TaskRepository;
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
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
public class TaskServiceTest {

    @InjectMocks
    private TaskService service;
    @Mock
    private TaskRepository taskRepository;
    @Spy
    private TaskMapper mapper = Mappers.getMapper(TaskMapper.class);

    private Clock fixedTime = Clock.fixed(Instant.ofEpochSecond(1),  ZoneId.systemDefault());
    private LocalDateTime now = LocalDateTime.now(fixedTime);

    @Test
    @DisplayName("CreateTask")
    void createTaskTest() {
        Long taskId = 1L;
        TaskRequest request = new TaskRequest();
        request.setTitle("title");
        request.setDescription("description");
        request.setCompleted(false);

        Task task = new Task(null, "title", "description", false, now);
        when(mapper.toEntity(request)).thenReturn(task);
        when(taskRepository.save(any(Task.class))).thenReturn(taskId);

        Long id = service.createTask(request);

        assertThat(id).isEqualTo(taskId);
        verify(taskRepository, times(1)).save(any(Task.class));
    }

}
