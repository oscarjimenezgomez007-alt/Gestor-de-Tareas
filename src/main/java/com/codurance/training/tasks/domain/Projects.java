package com.codurance.training.tasks.domain;

import java.time.Clock;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class Projects {
    private final Map<ProjectName, Project> projects = new LinkedHashMap<>();
    private final Clock clock;
    private long lastId = 0;

    public Projects(Clock clock) {
        this.clock = clock;
    }

    public void addProject(ProjectName name) {
        projects.put(name, new Project(name));
    }

    public void addTask(ProjectName projectName, Description description) {
        Project project = projectNamed(projectName);
        project.add(new Task(nextFreeId(), description, Day.today(clock)));
    }

    public void addTask(ProjectName projectName, TaskId id, Description description) {
        Project project = projectNamed(projectName);
        if (find(id).isPresent()) {
            throw new DomainError(ErrorKind.DUPLICATE_ID, id);
        }
        project.add(new Task(id, description, Day.today(clock)));
    }

    public void check(TaskId id) {
        taskIdentifiedBy(id).check();
    }

    public void uncheck(TaskId id) {
        taskIdentifiedBy(id).uncheck();
    }

    public void deadline(TaskId id, Day day) {
        taskIdentifiedBy(id).deadline(day);
    }

    public void delete(TaskId id) {
        for (Project project : projects.values()) {
            if (project.find(id).isPresent()) {
                project.remove(id);
                return;
            }
        }
        throw new DomainError(ErrorKind.UNKNOWN_TASK, id);
    }

    public Report view(TaskView view) {
        return view.arrange(this);
    }

    Report groupedByProject() {
        List<ReportGroup> groups = new ArrayList<>();
        for (Project project : projects.values()) {
            groups.add(project.toGroup());
        }
        return new Report(groups);
    }

    Tasks allTasks() {
        Tasks all = new Tasks();
        for (Project project : projects.values()) {
            project.addAllTo(all);
        }
        return all;
    }

    Report pendingDueOn(Day day) {
        List<ReportGroup> groups = new ArrayList<>();
        for (Project project : projects.values()) {
            project.pendingDueOnGroup(day).ifPresent(groups::add);
        }
        return new Report(groups);
    }

    private Project projectNamed(ProjectName name) {
        Project project = projects.get(name);
        if (project == null) {
            throw new DomainError(ErrorKind.UNKNOWN_PROJECT, name);
        }
        return project;
    }

    private Task taskIdentifiedBy(TaskId id) {
        return find(id).orElseThrow(() -> new DomainError(ErrorKind.UNKNOWN_TASK, id));
    }

    private Optional<Task> find(TaskId id) {
        for (Project project : projects.values()) {
            Optional<Task> found = project.find(id);
            if (found.isPresent()) {
                return found;
            }
        }
        return Optional.empty();
    }

    private TaskId nextFreeId() {
        TaskId candidate;
        do {
            candidate = new TaskId(String.valueOf(++lastId));
        } while (find(candidate).isPresent());
        return candidate;
    }
}
