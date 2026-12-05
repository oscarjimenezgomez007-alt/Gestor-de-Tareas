package com.codurance.training.tasks.domain;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

final class Tasks {
    private final List<Task> items = new ArrayList<>();

    void add(Task task) {
        items.add(task);
    }

    void addAllTo(Tasks target) {
        items.forEach(target::add);
    }

    Report groupedBy(Comparator<Task> order, Function<Task, Object> titleOf) {
        List<Task> sorted = new ArrayList<>(items);
        sorted.sort(order);
        Map<String, List<TaskRecord>> grouped = new LinkedHashMap<>();
        for (Task task : sorted) {
            grouped.computeIfAbsent(titleOf.apply(task).toString(), title -> new ArrayList<>()).add(task.toRecord());
        }
        List<ReportGroup> groups = new ArrayList<>();
        grouped.forEach((title, records) -> groups.add(new ReportGroup(title, records)));
        return new Report(groups);
    }

    void remove(TaskId id) {
        items.removeIf(task -> task.identifiedBy(id).isPresent());
    }

    Optional<Task> find(TaskId id) {
        for (Task task : items) {
            Optional<Task> match = task.identifiedBy(id);
            if (match.isPresent()) {
                return match;
            }
        }
        return Optional.empty();
    }

    Tasks pendingDueOn(Day day) {
        Tasks matching = new Tasks();
        for (Task task : items) {
            task.pendingDueOn(day).ifPresent(matching::add);
        }
        return matching;
    }

    Optional<ReportGroup> toNonEmptyGroup(Object title) {
        return items.isEmpty() ? Optional.<ReportGroup>empty() : Optional.of(toGroup(title));
    }

    ReportGroup toGroup(Object title) {
        List<TaskRecord> records = new ArrayList<>();
        for (Task task : items) {
            records.add(task.toRecord());
        }
        return new ReportGroup(title.toString(), records);
    }
}
