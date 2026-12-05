package com.codurance.training.tasks.domain;

import java.util.ArrayList;
import java.util.List;

public final class ReportGroup {
    private final String title;
    private final List<TaskRecord> tasks;

    public ReportGroup(String title, List<TaskRecord> tasks) {
        this.title = title;
        this.tasks = new ArrayList<>(tasks);
    }

    public String title() {
        return title;
    }

    public List<TaskRecord> tasks() {
        return new ArrayList<>(tasks);
    }
}
