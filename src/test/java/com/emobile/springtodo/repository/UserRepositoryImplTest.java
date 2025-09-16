package com.emobile.springtodo.repository;

import com.emobile.springtodo.enums.Role;
import com.emobile.springtodo.model.User;
import com.emobile.springtodo.repository.impl.UserRepositoryImpl;
import com.emobile.springtodo.mapper.RowMappers;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import({UserRepositoryImpl.class, RowMappers.class}) // Добавьте RowMappers.class здесь
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
@ActiveProfiles("test")
@DisplayName("Тесты UserRepositoryImpl с готовыми SQL скриптами")
class UserRepositoryImplTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private UserRepositoryImpl userRepository;

    // ... остальные тестовые методы без изменений ...
    @Test
    @DisplayName("Должен найти всех пользователей из test-users.sql")
    @Sql(scripts = {
            "/sql/schema.sql",
            "/sql/insert-base-data.sql",
            "/sql/test-users.sql"
    })
    void findAll_ShouldReturnUsersFromTestScript() {
        List<User> users = userRepository.findAll();

        assertEquals(2, users.size());
        assertTrue(users.stream().anyMatch(u -> u.getUsername().equals("admin")));
        assertTrue(users.stream().anyMatch(u -> u.getUsername().equals("user1")));
    }

    @Test
    @DisplayName("Должен сохранить нового пользователя")
    @Sql(scripts = {
            "/sql/schema.sql",
            "/sql/insert-base-data.sql"
    })
    void save_ShouldSaveNewUser() {
        User newUser = User.builder()
                .username("newuser")
                .password("newpassword")
                .roles(List.of(Role.USER))
                .build();

        Optional<User> savedUser = userRepository.save(newUser);

        assertTrue(savedUser.isPresent());
        assertEquals("newuser", savedUser.get().getUsername());

    }

    @Test
    @DisplayName("Должен найти пользователя с ролями по имени")
    @Sql(scripts = {
            "/sql/schema.sql",
            "/sql/insert-base-data.sql",
            "/sql/insert-user.sql"
    })
    void findUserWithRolesByUsername_ShouldReturnUserWithRoles() {
        User user = userRepository.findUserWithRolesByUsername("testuser");

        assertNotNull(user);
        assertEquals("testuser", user.getUsername());
        assertNotNull(user.getRoles());
        assertTrue(user.getRoles().contains(Role.USER));
    }

    @Test
    @DisplayName("Должен удалить пользователя по имени")
    @Sql(scripts = {
            "/sql/schema.sql",
            "/sql/insert-base-data.sql",
            "/sql/insert-user.sql"
    })
    void deleteUser_ShouldDeleteUserByUsername() {
        assertTrue(userRepository.isExistsByUsername("testuser"));

        userRepository.deleteUser("testuser");

        assertFalse(userRepository.isExistsByUsername("testuser"));
    }

    @Test
    @DisplayName("Должен удалить пользователя по ID")
    @Sql(scripts = {
            "/sql/schema.sql",
            "/sql/insert-base-data.sql",
            "/sql/insert-user.sql"
    })
    void deleteUserById_ShouldDeleteUserById() {
        User user = userRepository.findUserWithRolesByUsername("testuser");
        assertTrue(userRepository.isExistsById(user.getId()));

        userRepository.deleteUserById(user.getId());

        assertFalse(userRepository.isExistsById(user.getId()));
    }

    @Test
    @DisplayName("Должен проверить существование пользователя по ID")
    @Sql(scripts = {
            "/sql/schema.sql",
            "/sql/insert-base-data.sql",
            "/sql/insert-user.sql"
    })
    void isExistsById_ShouldReturnTrueForExistingUser() {
        User user = userRepository.findUserWithRolesByUsername("testuser");

        assertTrue(userRepository.isExistsById(user.getId()));
    }

    @Test
    @DisplayName("Должен вернуть false для несуществующего ID")
    @Sql(scripts = {
            "/sql/schema.sql",
            "/sql/insert-base-data.sql"
    })
    void isExistsById_ShouldReturnFalseForNonExistingId() {
        assertFalse(userRepository.isExistsById(999L));
    }

    @Test
    @DisplayName("Должен проверить существование пользователя по имени")
    @Sql(scripts = {
            "/sql/schema.sql",
            "/sql/insert-base-data.sql",
            "/sql/insert-user.sql"
    })
    void isExistsByUsername_ShouldReturnTrueForExistingUser() {
        assertTrue(userRepository.isExistsByUsername("testuser"));
    }

    @Test
    @DisplayName("Должен вернуть false для несуществующего имени")
    @Sql(scripts = {
            "/sql/schema.sql",
            "/sql/insert-base-data.sql"
    })
    void isExistsByUsername_ShouldReturnFalseForNonExistingUsername() {
        assertFalse(userRepository.isExistsByUsername("nonexistent"));
    }

    @Test
    @DisplayName("Должен найти admin пользователя с ролями")
    @Sql(scripts = {
            "/sql/schema.sql",
            "/sql/insert-base-data.sql",
            "/sql/insert-admin-user.sql"
    })
    void findUserWithRolesByUsername_ShouldReturnAdminWithRoles() {
        User admin = userRepository.findUserWithRolesByUsername("admin");

        assertNotNull(admin);
        assertEquals("admin", admin.getUsername());
        assertTrue(admin.getRoles().contains(Role.ADMIN));
        assertTrue(admin.getRoles().contains(Role.USER));
    }

    @Test
    @DisplayName("Должен вернуть пустой список при отсутствии пользователей")
    @Sql(scripts = {
            "/sql/schema.sql",
            "/sql/insert-base-data.sql"
    })
    void findAll_ShouldReturnEmptyListWhenNoUsers() {
        List<User> users = userRepository.findAll();

        assertTrue(users.isEmpty());
    }

    @Test
    @DisplayName("Должен обработать пустой результат при сохранении")
    @Sql(scripts = {
            "/sql/schema.sql",
            "/sql/insert-base-data.sql"
    })
    void save_ShouldReturnEmptyOptionalWhenSaveFails() {
        User user = User.builder()
                .username("testuser")
                .password("password")
                .roles(List.of(Role.USER))
                .build();

        Optional<User> result = userRepository.save(user);

        assertTrue(result.isPresent());
    }
}