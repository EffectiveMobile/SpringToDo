package com.emobile.springtodo.metrics;

import com.emobile.springtodo.repository.TaskRepositoryHibernate;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CompletedTaskMetric {

    private final TaskRepositoryHibernate taskRepositoryHibernate;
    private final MeterRegistry meterRegistry;

    @PostConstruct
    public void register() {
        Gauge.builder("tasks.completed.count", this, CompletedTaskMetric::getCompletedCountAllTasks)
                .description("Total number of tasks completed")
                .register(meterRegistry);
    }

    public int getCompletedCountAllTasks() {
        return taskRepositoryHibernate.completedCountAllTasks();
    }
}
