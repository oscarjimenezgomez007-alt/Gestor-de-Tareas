package com.codurance.training.tasks.domain;

import java.util.Optional;

final class Project {
    private final ProjectName name;
    private final Tasks tasks = new Tasks();

    Project(ProjectName name) {
        this.name = name;
    }

    void add(Task task) {
        tasks.add(task);
    }

    void addAllTo(Tasks target) {
        tasks.addAllTo(target);
    }

    void remove(TaskId id) {
        tasks.remove(id);
    }

    Optional<Task> find(TaskId id) {
        return tasks.find(id);
    }

    Optional<ReportGroup> pendingDueOnGroup(Day day) {
        return tasks.pendingDueOn(day).toNonEmptyGroup(name);
    }

    ReportGroup toGroup() {
        return tasks.toGroup(name);
    }
}
