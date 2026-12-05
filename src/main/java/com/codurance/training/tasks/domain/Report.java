package com.codurance.training.tasks.domain;

import java.util.ArrayList;
import java.util.List;

public final class Report {
    private final List<ReportGroup> groups;

    public Report(List<ReportGroup> groups) {
        this.groups = new ArrayList<>(groups);
    }

    public List<ReportGroup> groups() {
        return new ArrayList<>(groups);
    }
}
