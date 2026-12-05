package com.codurance.training.tasks.domain;

import java.util.List;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public final class ViewsTest {
    private final AdjustableClock clock = new AdjustableClock("2026-12-01T09:00:00Z");
    private final Projects projects = new Projects(clock);

    @Before
    public void addTasksOnDifferentDays() {
        projects.addProject(new ProjectName("a"));
        projects.addProject(new ProjectName("b"));
        projects.addTask(new ProjectName("a"), new Description("first"));
        clock.setTo("2026-12-03T09:00:00Z");
        projects.addTask(new ProjectName("b"), new Description("second"));
        clock.setTo("2026-12-02T09:00:00Z");
        projects.addTask(new ProjectName("a"), new Description("third"));
    }

    @Test
    public void byDateOrdersGroupsByCreationDay() {
        List<ReportGroup> groups = projects.view(new ByDateView()).groups();

        assertEquals(3, groups.size());
        assertEquals("2026-12-01", groups.get(0).title());
        assertEquals("1", groups.get(0).tasks().get(0).id());
        assertEquals("2026-12-02", groups.get(1).title());
        assertEquals("3", groups.get(1).tasks().get(0).id());
        assertEquals("2026-12-03", groups.get(2).title());
        assertEquals("2", groups.get(2).tasks().get(0).id());
    }

    @Test
    public void byDeadlineOrdersByDeadlineAndPutsUndatedTasksLast() {
        projects.deadline(new TaskId("2"), new Day("2026-12-10"));
        projects.deadline(new TaskId("3"), new Day("2026-12-09"));

        List<ReportGroup> groups = projects.view(new ByDeadlineView()).groups();

        assertEquals(3, groups.size());
        assertEquals("2026-12-09", groups.get(0).title());
        assertEquals("3", groups.get(0).tasks().get(0).id());
        assertEquals("2026-12-10", groups.get(1).title());
        assertEquals("No deadline", groups.get(2).title());
        assertEquals("1", groups.get(2).tasks().get(0).id());
    }

    @Test
    public void tasksSharingADeadlineAreGroupedTogether() {
        projects.deadline(new TaskId("1"), new Day("2026-12-09"));
        projects.deadline(new TaskId("2"), new Day("2026-12-09"));

        List<ReportGroup> groups = projects.view(new ByDeadlineView()).groups();

        assertEquals("2026-12-09", groups.get(0).title());
        assertEquals(2, groups.get(0).tasks().size());
        assertEquals("No deadline", groups.get(1).title());
    }

    @Test
    public void byProjectKeepsProjectsAndTaskOrder() {
        List<ReportGroup> groups = projects.view(new ByProjectView()).groups();

        assertEquals("a", groups.get(0).title());
        assertEquals(2, groups.get(0).tasks().size());
        assertEquals("b", groups.get(1).title());
    }
}
