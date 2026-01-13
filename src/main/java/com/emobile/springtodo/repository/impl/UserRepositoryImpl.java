package com.emobile.springtodo.repository.impl;

import com.emobile.springtodo.enums.Role;
import com.emobile.springtodo.mapper.RowMappers;
import com.emobile.springtodo.model.User;
import com.emobile.springtodo.repository.UserRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
@RequiredArgsConstructor
public class UserRepositoryImpl implements UserRepository {

    private final JdbcTemplate jdbcTemplate;
    private final RowMappers mapper;

    @Override
    public List<User> findAll() {
        String sql = "select * from users";
        return jdbcTemplate.query(sql, mapper.userRowMapper);

    }

    @Override
    public Optional<User> save(User user) {
        String sql = "INSERT INTO users (username, password) VALUES (?, ?) RETURNING *";
        Optional<User> savedUser = jdbcTemplate.query(sql, mapper.userRowMapper,
                        user.getUsername(), user.getPassword())
                .stream()
                .findFirst();
        if (savedUser.isPresent()) {
            addRoleToUser(savedUser.get().getId(), user.getRoles());
            return savedUser;
        }
        return Optional.empty();
    }

    @Override
    public User findUserWithRolesByUsername(String username) {
        String userSql = "SELECT id, username, password FROM users WHERE username = ?";
        User user = jdbcTemplate.queryForObject(userSql, mapper.userRowMapper, username);

        String rolesSql = """
                SELECT r.name as role_name
                FROM users_roles ur
                JOIN roles r ON ur.role_id = r.id
                WHERE ur.user_id = ?
                """;

        assert user != null;
        List<Role> roles = jdbcTemplate.query(rolesSql, mapper.roleRowMapper, user.getId());
        user.setRoles(roles);

        return user;
    }

    @Override
    public void deleteUser(String username) {
        String sql = "DELETE FROM users WHERE username = ?";
        jdbcTemplate.update(sql, username);
    }

    @Override
    public void deleteUserById(Long id) {
        String sql = "DELETE FROM users WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }

    @Override
    public boolean isExistsById(Long id) {
        String sql = "SELECT COUNT(*) FROM users WHERE id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, id);
        return count != null && count > 0;
    }

    public boolean isExistsByUsername(String username) {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, username);
        return count != null && count > 0;
    }


    private void addRoleToUser(Long userId, List<Role> roles) {
        String sql = "INSERT INTO users_roles (user_id, role_id) " +
                "SELECT ?, id FROM roles WHERE name = ?";

        roles.forEach(role -> jdbcTemplate.update(sql, userId, role.toString()));
    }

}
