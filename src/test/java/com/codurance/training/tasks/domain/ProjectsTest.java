package com.codurance.training.tasks.domain;

import java.util.List;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

public final class ProjectsTest {
    private final Projects projects = new Projects();

    @Test
    public void startsWithoutProjects() {
        assertEquals(0, projects.view(new ByProjectView()).groups().size());
    }

    @Test
    public void groupsTasksByProjectInInsertionOrder() {
        projects.addProject(new ProjectName("b"));
        projects.addProject(new ProjectName("a"));
        projects.addTask(new ProjectName("a"), new Description("first"));
        projects.addTask(new ProjectName("b"), new Description("second"));

        List<ReportGroup> groups = projects.view(new ByProjectView()).groups();

        assertEquals("b", groups.get(0).title());
        assertEquals("2", groups.get(0).tasks().get(0).id());
        assertEquals("a", groups.get(1).title());
        assertEquals("1", groups.get(1).tasks().get(0).id());
    }

    @Test
    public void checksAndUnchecksATask() {
        projects.addProject(new ProjectName("p"));
        projects.addTask(new ProjectName("p"), new Description("work"));

        projects.check(new TaskId("1"));
        assertEquals(true, onlyTask().done());

        projects.uncheck(new TaskId("1"));
        assertEquals(false, onlyTask().done());
    }

    @Test
    public void failedTaskCreationDoesNotConsumeAnId() {
        projects.addProject(new ProjectName("p"));
        try {
            projects.addTask(new ProjectName("missing"), new Description("x"));
            fail();
        } catch (DomainError expected) {
            assertEquals(ErrorKind.UNKNOWN_PROJECT, expected.toRecord().kind());
        }
        projects.addTask(new ProjectName("p"), new Description("x"));
        assertEquals("1", onlyTask().id());
    }

    @Test
    public void reportsUnknownTask() {
        try {
            projects.check(new TaskId("9"));
            fail();
        } catch (DomainError expected) {
            assertEquals(ErrorKind.UNKNOWN_TASK, expected.toRecord().kind());
            assertEquals("9", expected.toRecord().offendingValue());
        }
    }

    @Test
    public void assignsADeadline() {
        projects.addProject(new ProjectName("p"));
        projects.addTask(new ProjectName("p"), new Description("work"));

        projects.deadline(new TaskId("1"), new Day("2026-12-24"));

        assertEquals("2026-12-24", onlyTask().deadline());
    }

    private TaskRecord onlyTask() {
        return projects.view(new ByProjectView()).groups().get(0).tasks().get(0);
    }
}
