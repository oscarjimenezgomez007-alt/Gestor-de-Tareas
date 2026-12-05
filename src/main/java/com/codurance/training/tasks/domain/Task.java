package com.codurance.training.tasks.domain;

import java.util.Optional;

final class Task {
    private final TaskId id;
    private final Description description;
    private final Day createdOn;
    private boolean done;
    private Optional<Day> deadline = Optional.empty();

    Task(TaskId id, Description description, Day createdOn) {
        this.id = id;
        this.description = description;
        this.createdOn = createdOn;
        this.done = false;
    }

    void check() {
        done = true;
    }

    void uncheck() {
        done = false;
    }

    void deadline(Day day) {
        deadline = Optional.of(day);
    }

    Optional<Task> identifiedBy(TaskId candidate) {
        return id.equals(candidate) ? Optional.of(this) : Optional.<Task>empty();
    }

    Optional<Task> pendingDueOn(Day day) {
        return !done && deadline.filter(day::equals).isPresent() ? Optional.of(this) : Optional.<Task>empty();
    }

    TaskRecord toRecord() {
        return new TaskRecord(id.toString(), description.toString(), done, deadline.map(Day::toString).orElse(""));
    }
}
