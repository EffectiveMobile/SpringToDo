package com.emobile.springtodo.metrics;

import com.emobile.springtodo.repository.TaskRepository;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

@Component
public class CompletedTaskMetric {

    private final TaskRepository repository;
    private final MeterRegistry registry;

    public CompletedTaskMetric(TaskRepository repository, MeterRegistry registry) {
        this.repository = repository;
        this.registry = registry;
    }

    @PostConstruct
    public void registerMetric() {
        Gauge.builder("tasks.completed.count", this, CompletedTaskMetric::getCompletedTaskCount)
                .description("Количество завершенных задач")
                .register(registry);
    }

    public int getCompletedTaskCount() {
        return repository.countCompleted();
    }
}
