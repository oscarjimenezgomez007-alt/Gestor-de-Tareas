package com.codurance.training.tasks.domain;

import java.time.Clock;

public final class TodayView implements TaskView {
    private final Clock clock;

    public TodayView(Clock clock) {
        this.clock = clock;
    }

    @Override
    public Report arrange(Projects projects) {
        return projects.pendingDueOn(Day.today(clock));
    }
}
