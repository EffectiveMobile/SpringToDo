package com.emobile.springtodo.service;

import com.emobile.springtodo.dto.request.ToDoRequestDto;
import com.emobile.springtodo.dto.response.DeleteResponseDto;
import com.emobile.springtodo.dto.response.ToDoResponseDto;
import com.emobile.springtodo.entity.ToDo;
import com.emobile.springtodo.exception.ToDoNotFoundException;
import com.emobile.springtodo.mapper.ToDoMapper;
import com.emobile.springtodo.repository.impl.JDBCToDoRepositoryImpl;
import com.emobile.springtodo.service.impl.ToDoServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.emobile.springtodo.util.TestDataFactory.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ToDoServiceTest {

    private static final String FIXED_ID = "00000000-0000-0000-0000-000000000001";
    private static final LocalDateTime FIXED_DATE = LocalDateTime.of(2026, 1, 1, 12, 0);

    @Mock
    private JDBCToDoRepositoryImpl repository;

    @Mock
    private ToDoMapper mapper;

    @InjectMocks
    private ToDoServiceImpl service;

    @Test
    @DisplayName("should save ToDo and return response")
    void save_shouldReturnResponse() {
        ToDoRequestDto requestDto = createRequestDto("Test ToDo", FIXED_DATE, false);
        ToDo entity = createToDo(FIXED_ID, "Test ToDo", FIXED_DATE, false);
        ToDoResponseDto expectedResponseDto = createResponseDto(entity);

        when(mapper.fromRequestToEntity(requestDto)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.fromEntityToResponseDto(entity)).thenReturn(expectedResponseDto);

        ToDoResponseDto actualResponse = service.save(requestDto);

        assertThat(actualResponse).isEqualTo(expectedResponseDto);
        verify(repository).save(entity);
    }

    @Test
    @DisplayName("should find ToDo by id")
    void findById_whenPresent_shouldReturnResponse() {
        ToDo entity = createToDo(FIXED_ID, "Test ToDo", FIXED_DATE, false);
        ToDoResponseDto expectedResponseDto = createResponseDto(entity);

        when(repository.findById(UUID.fromString(FIXED_ID))).thenReturn(Optional.of(entity));
        when(mapper.fromEntityToResponseDto(entity)).thenReturn(expectedResponseDto);

        ToDoResponseDto actualResponse = service.findById(UUID.fromString(FIXED_ID));

        assertThat(actualResponse).isEqualTo(expectedResponseDto);
        verify(repository).findById(UUID.fromString(FIXED_ID));
    }

    @Test
    @DisplayName("should throw exception when ToDo not found by id")
    void findById_whenNotPresent_shouldThrow() {
        when(repository.findById(UUID.fromString(FIXED_ID))).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(UUID.fromString(FIXED_ID)))
                .isInstanceOf(ToDoNotFoundException.class)
                .hasMessageContaining(FIXED_ID);

        verify(repository).findById(UUID.fromString(FIXED_ID));
    }

    @Test
    @DisplayName("should update ToDo and return response")
    void update_whenPresent_shouldReturnResponse() {
        ToDoRequestDto requestDto = createRequestDto("Test ToDo", FIXED_DATE, false);
        ToDo entity = createToDo(FIXED_ID, "Test ToDo", FIXED_DATE, false);
        ToDoResponseDto expectedResponseDto = createResponseDto(entity);

        when(mapper.fromRequestToEntity(requestDto)).thenReturn(entity);
        when(repository.update(entity, UUID.fromString(FIXED_ID))).thenReturn(entity);
        when(mapper.fromEntityToResponseDto(entity)).thenReturn(expectedResponseDto);

        ToDoResponseDto actualResponseDto = service.update(requestDto, UUID.fromString(FIXED_ID));

        assertThat(actualResponseDto).isEqualTo(expectedResponseDto);
        verify(repository).update(entity, UUID.fromString(FIXED_ID));
    }

    @Test
    @DisplayName("should delete ToDo and return response")
    void delete_whenPresent_shouldReturnResponse() {
        doNothing().when(repository).delete(UUID.fromString(FIXED_ID));

        DeleteResponseDto result = service.delete(UUID.fromString(FIXED_ID));

        assertThat(result.message()).isEqualTo("ToDo has been deleted successfully");
        assertThat(result.id()).isEqualTo(UUID.fromString(FIXED_ID));
        verify(repository).delete(UUID.fromString(FIXED_ID));
    }

    @Test
    @DisplayName("should return list of ToDos")
    void findAll_shouldReturnList() {
        ToDo entity = createToDo(FIXED_ID, "Test ToDo", FIXED_DATE, false);
        ToDoResponseDto responseDto = createResponseDto(entity);

        List<ToDo> entities = List.of(entity, entity);
        List<ToDoResponseDto> expectedResponse = List.of(responseDto, responseDto);

        when(repository.findAll(5, 1)).thenReturn(entities);
        when(mapper.fromEntityToResponseDto(entity)).thenReturn(responseDto);

        List<ToDoResponseDto> actualResponse = service.findAll(5, 1);

        assertThat(actualResponse).isEqualTo(expectedResponse);
        verify(repository).findAll(5, 1);
    }
}
