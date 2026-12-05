package com.codurance.training.tasks.domain;

public final class TaskRecord {
    private final String id;
    private final String description;
    private final boolean done;
    private final String deadline;

    public TaskRecord(String id, String description, boolean done, String deadline) {
        this.id = id;
        this.description = description;
        this.done = done;
        this.deadline = deadline;
    }

    public String id() {
        return id;
    }

    public String description() {
        return description;
    }

    public boolean done() {
        return done;
    }

    public String deadline() {
        return deadline;
    }
}
