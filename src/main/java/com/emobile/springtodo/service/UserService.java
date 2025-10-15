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
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@RequiredArgsConstructor
@Service
@CacheConfig(cacheNames = "users")
public class UserService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final MeterRegistry meterRegistry;

    private Counter userRegisteredCounter;
    private Counter userDeletedCounter;
    private AtomicInteger totalUsers = new AtomicInteger(0);

    @PostConstruct
    public void initMetrics() {
        this.userRegisteredCounter = Counter.builder("user.registered.total")
                .description("Total number of user registrations")
                .register(meterRegistry);

        this.userDeletedCounter = Counter.builder("user.deleted.total")
                .description("Total number of users deleted")
                .register(meterRegistry);

        Gauge.builder("user.total.current", totalUsers, AtomicInteger::get)
                .description("Current number of registered users")
                .register(meterRegistry);

        updateUserCount();
    }

    private void updateUserCount() {
        totalUsers.set(repository.findAll().size());
    }

    @CacheEvict(allEntries = true)
    @Transactional
    public UserDto save(AuthRequest request) {
        List<Role> roles = new ArrayList<>();
        roles.add(Role.USER);
        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .roles(roles)
                .build();

        User savedUser = repository.save(user).orElseThrow(()->new UserIsPresentException(request.getUsername()));

        userRegisteredCounter.increment();
        totalUsers.incrementAndGet();

        return userMapper.toDto(savedUser);
    }

    @Cacheable(key = "'all_users'")
    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return repository.findAll();
    }

    @CacheEvict(allEntries = true)
    @Transactional
    public void deleteUser(String username) {
        if (!repository.isExistsByUsername(username)) {
            throw new UserNotFoundException(username);
        }
        repository.deleteUser(username);
        userDeletedCounter.increment();
        totalUsers.decrementAndGet();
    }

    @CacheEvict(allEntries = true)
    @Transactional
    public void deleteUserById(Long id) {
        if (!repository.isExistsById(id)) {
            throw new UserNotFoundException(id);
        }
        repository.deleteUserById(id);
        userDeletedCounter.increment();
        totalUsers.decrementAndGet();
    }

}