package com.emobile.springtodo.service;

import com.emobile.springtodo.dto.AuthRequest;
import com.emobile.springtodo.dto.UserDto;
import com.emobile.springtodo.enums.Role;
import com.emobile.springtodo.exception.UserIsPresentException;
import com.emobile.springtodo.exception.UserNotFoundException;
import com.emobile.springtodo.mapper.UserMapper;
import com.emobile.springtodo.model.User;
import com.emobile.springtodo.repository.UserRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Тесты для UserService")
class UserServiceTest {

    @InjectMocks
    private UserService userService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserMapper userMapper;

    @Mock
    private MeterRegistry meterRegistry;

    private Counter userRegisteredCounter;
    private Counter userDeletedCounter;

    @BeforeEach
    void setUp() {
        userRegisteredCounter = mock(Counter.class);
        userDeletedCounter = mock(Counter.class);

        try (MockedStatic<Counter> counterStatic = mockStatic(Counter.class);
             MockedStatic<Gauge> gaugeStatic = mockStatic(Gauge.class)) {

            Counter.Builder registeredCounterBuilder = mock(Counter.Builder.class);
            Counter.Builder deletedCounterBuilder = mock(Counter.Builder.class);
            Gauge.Builder gaugeBuilder = mock(Gauge.Builder.class);

            counterStatic.when(() -> Counter.builder("user.registered.total"))
                    .thenReturn(registeredCounterBuilder);
            when(registeredCounterBuilder.description(anyString())).thenReturn(registeredCounterBuilder);
            when(registeredCounterBuilder.register(meterRegistry)).thenReturn(userRegisteredCounter);

            counterStatic.when(() -> Counter.builder("user.deleted.total"))
                    .thenReturn(deletedCounterBuilder);
            when(deletedCounterBuilder.description(anyString())).thenReturn(deletedCounterBuilder);
            when(deletedCounterBuilder.register(meterRegistry)).thenReturn(userDeletedCounter);

            gaugeStatic.when(() -> Gauge.builder(eq("user.total.current"), any(), any()))
                    .thenReturn(gaugeBuilder);
            when(gaugeBuilder.description(anyString())).thenReturn(gaugeBuilder);
            when(gaugeBuilder.register(meterRegistry)).thenReturn(null);

            when(userRepository.findAll()).thenReturn(Collections.emptyList());

            userService = new UserService(userRepository, passwordEncoder, userMapper, meterRegistry);
            userService.initMetrics();
        }
    }

    @Test
    @DisplayName("Должен успешно сохранить нового пользователя")
    void save_ShouldSaveUser_WhenUserDoesNotExist() {
        AuthRequest request = new AuthRequest("testuser", "password");
        User user = User.builder()
                .username("testuser")
                .password("encodedPassword")
                .roles(List.of(Role.USER))
                .build();
        UserDto userDto = new UserDto("testuser");

        when(passwordEncoder.encode("password")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(Optional.of(user));
        when(userMapper.toDto(user)).thenReturn(userDto);

        UserDto result = userService.save(request);

        assertNotNull(result);
        assertEquals("testuser", result.getUsername());
        verify(passwordEncoder, times(1)).encode("password");
        verify(userRepository, times(1)).save(any(User.class));
        verify(userMapper, times(1)).toDto(user);
        verify(userRegisteredCounter, times(1)).increment();
    }

    @Test
    @DisplayName("Должен выбросить UserIsPresentException при попытке сохранить существующего пользователя")
    void save_ShouldThrowUserIsPresentException_WhenUserExists() {
        AuthRequest request = new AuthRequest("testuser", "password");

        when(passwordEncoder.encode("password")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(Optional.empty());

        assertThrows(UserIsPresentException.class, () -> userService.save(request));

        verify(passwordEncoder, times(1)).encode("password");
        verify(userRepository, times(1)).save(any(User.class));
        verify(userRegisteredCounter, never()).increment();
    }

    @Test
    @DisplayName("Должен вернуть список всех пользователей")
    void getAllUsers_ShouldReturnListOfUsers() {
        User user = User.builder()
                .username("testuser")
                .password("encodedPassword")
                .roles(List.of(Role.USER))
                .build();
        List<User> users = List.of(user);
        when(userRepository.findAll()).thenReturn(users);

        List<User> result = userService.getAllUsers();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("testuser", result.getFirst().getUsername());
        verify(userRepository, times(2)).findAll();
    }

    @Test
    @DisplayName("Должен вернуть пустой список, если пользователей нет")
    void getAllUsers_ShouldReturnEmptyList_WhenNoUsersExist() {
        when(userRepository.findAll()).thenReturn(Collections.emptyList());

        List<User> result = userService.getAllUsers();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(userRepository, times(2)).findAll();
    }

    @Test
    @DisplayName("Должен успешно удалить пользователя по имени")
    void deleteUser_ShouldDeleteUser_WhenUserExists() {
        String username = "testuser";
        when(userRepository.isExistsByUsername(username)).thenReturn(true);

        userService.deleteUser(username);

        verify(userRepository, times(1)).isExistsByUsername(username);
        verify(userRepository, times(1)).deleteUser(username);
        verify(userDeletedCounter, times(1)).increment();
    }

    @Test
    @DisplayName("Должен выбросить UserNotFoundException при попытке удаления несуществующего пользователя по имени")
    void deleteUser_ShouldThrowUserNotFoundException_WhenUserDoesNotExist() {
        String username = "nonexistent";
        when(userRepository.isExistsByUsername(username)).thenReturn(false);

        assertThrows(UserNotFoundException.class, () -> userService.deleteUser(username));
        verify(userRepository, times(1)).isExistsByUsername(username);
        verify(userRepository, never()).deleteUser(username);
        verify(userDeletedCounter, never()).increment();
    }

    @Test
    @DisplayName("Должен успешно удалить пользователя по ID")
    void deleteUserById_ShouldDeleteUser_WhenUserExists() {
        Long id = 1L;
        when(userRepository.isExistsById(id)).thenReturn(true);

        userService.deleteUserById(id);

        verify(userRepository, times(1)).isExistsById(id);
        verify(userRepository, times(1)).deleteUserById(id);
        verify(userDeletedCounter, times(1)).increment();
    }

    @Test
    @DisplayName("Должен выбросить UserNotFoundException при попытке удаления несуществующего пользователя по ID")
    void deleteUserById_ShouldThrowUserNotFoundException_WhenUserDoesNotExist() {
        Long id = 999L;
        when(userRepository.isExistsById(id)).thenReturn(false);

        assertThrows(UserNotFoundException.class, () -> userService.deleteUserById(id));

        verify(userRepository, times(1)).isExistsById(id);
        verify(userRepository, never()).deleteUserById(id);
        verify(userDeletedCounter, never()).increment();
    }
}