package com.codurance.training.tasks.domain;

import java.util.Optional;

final class Task {
    private final TaskId id;
    private final Description description;
    private boolean done;

    Task(TaskId id, Description description) {
        this.id = id;
        this.description = description;
        this.done = false;
    }

    void check() {
        done = true;
    }

    void uncheck() {
        done = false;
    }

    Optional<Task> identifiedBy(TaskId candidate) {
        return id.equals(candidate) ? Optional.of(this) : Optional.<Task>empty();
    }

    TaskRecord toRecord() {
        return new TaskRecord(id.toString(), description.toString(), done);
    }
}
