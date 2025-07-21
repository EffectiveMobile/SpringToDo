package com.emobile.springtodo.service;

import com.emobile.springtodo.dto.TaskRequest;
import com.emobile.springtodo.entity.Tasks;
import com.emobile.springtodo.mapper.TaskMapper;
import com.emobile.springtodo.repository.TaskRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class TasksServiceTest {

    private final TaskRepository repo = mock(TaskRepository.class);
    private final TaskMapper mapper = mock(TaskMapper.class);
    private final TaskService service = new TaskService(repo, mapper);

    @Test
    @DisplayName("Создание задачи")
    void createTask() {
        TaskRequest request = new TaskRequest();
        request.setTitle("Hello");
        request.setDescription("Desc");
        request.setCompleted(false);

        Tasks tasks = new Tasks(null, "Hello", "Desc", false, null);
        when(mapper.toEntity(request)).thenReturn(tasks);
        when(repo.save(any(Tasks.class))).thenReturn(1L);

        Long id = service.create(request);

        assertThat(id).isEqualTo(1L);
        verify(repo, times(1)).save(any(Tasks.class));
    }
}
