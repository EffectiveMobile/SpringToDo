package com.emobile.springtodo.metrics;

import com.emobile.springtodo.repository.impl.JDBCToDoRepositoryImpl;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
public class ToDoMetrics {

    private final JDBCToDoRepositoryImpl repository;
    private final MeterRegistry meterRegistry;

    @PostConstruct
    public void initMetrics() {
        Gauge.builder("todo.completed.count", repository, repo ->
                        repo.countByDone(true))
                .description("Number of completed ToDo tasks")
                .register(meterRegistry);

        Gauge.builder("todo.pending.count", repository, repo ->
                        repo.countByDone(false))
                .description("Number of pending ToDo tasks")
                .register(meterRegistry);

        Gauge.builder("todo.total.count", repository, JDBCToDoRepositoryImpl::countAll)
                .description("Total number of ToDo tasks")
                .register(meterRegistry);
    }
}

