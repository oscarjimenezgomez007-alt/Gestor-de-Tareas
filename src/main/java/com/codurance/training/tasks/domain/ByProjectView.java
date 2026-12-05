package com.codurance.training.tasks.domain;

public final class ByProjectView implements TaskView {
    @Override
    public Report arrange(Projects projects) {
        return projects.groupedByProject();
    }
}
