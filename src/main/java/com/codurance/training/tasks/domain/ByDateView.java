package com.codurance.training.tasks.domain;

public final class ByDateView implements TaskView {
    @Override
    public Report arrange(Projects projects) {
        return projects.allTasks().groupedBy(Task.byCreationDay(), Task::createdOn);
    }
}
