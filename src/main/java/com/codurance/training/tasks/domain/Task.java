package com.codurance.training.tasks.domain;

import java.util.Comparator;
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

    static Comparator<Task> byCreationDay() {
        return (first, second) -> first.createdOn.compareTo(second.createdOn);
    }

    static Comparator<Task> byDeadlineWithUndatedLast() {
        return (first, second) -> {
            if (first.deadline.isPresent() && second.deadline.isPresent()) {
                return first.deadline.get().compareTo(second.deadline.get());
            }
            if (first.deadline.isPresent()) {
                return -1;
            }
            return second.deadline.isPresent() ? 1 : 0;
        };
    }

    Day createdOn() {
        return createdOn;
    }

    Optional<Day> deadline() {
        return deadline;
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
