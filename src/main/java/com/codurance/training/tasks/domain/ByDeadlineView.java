package com.codurance.training.tasks.domain;

public final class ByDeadlineView implements TaskView {
    private static final String NO_DEADLINE = "No deadline";

    @Override
    public Report arrange(Projects projects) {
        return projects.allTasks().groupedBy(
                Task.byDeadlineWithUndatedLast(),
                task -> task.deadline().map(day -> (Object) day).orElse(NO_DEADLINE));
    }
}
