package com.emobile.springtodo.controller;

import com.emobile.springtodo.controller.openapi.UserApi;
import com.emobile.springtodo.model.User;
import com.emobile.springtodo.service.UserService;
import lombok.RequiredArgsConstructor;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/users")
@RequiredArgsConstructor
@RestController
public class UserController implements UserApi {

    private final UserService service;

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public List<User> getAllUsers() {
        return service.getAllUsers();
    }

    @Override
    @DeleteMapping
    public void deleteUser(@AuthenticationPrincipal UserDetails userDetails) {
        service.deleteUser(userDetails.getUsername());
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public void deleteUserById(@PathVariable Long id) {
        service.deleteUserById(id);
    }

}
