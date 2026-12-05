package com.codurance.training.tasks.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

final class Tasks {
    private final List<Task> items = new ArrayList<>();

    void add(Task task) {
        items.add(task);
    }

    Optional<Task> find(TaskId id) {
        for (Task task : items) {
            Optional<Task> match = task.identifiedBy(id);
            if (match.isPresent()) {
                return match;
            }
        }
        return Optional.empty();
    }

    ReportGroup toGroup(Object title) {
        List<TaskRecord> records = new ArrayList<>();
        for (Task task : items) {
            records.add(task.toRecord());
        }
        return new ReportGroup(title.toString(), records);
    }
}
