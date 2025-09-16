package com.emobile.springtodo.repository;

import com.emobile.springtodo.model.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository {

    List<User> findAll();

    Optional<User> save(User user);

    User findUserWithRolesByUsername(String username);

    void deleteUser(String username);

    void deleteUserById(Long id);

    boolean isExistsById(Long id);

    boolean isExistsByUsername(String username);

}
