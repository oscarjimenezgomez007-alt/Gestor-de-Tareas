package com.codurance.training.tasks.domain;

import java.util.Objects;

public final class TaskId {
    private final String value;

    public TaskId(String value) {
        this.value = value;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof TaskId && Objects.equals(value, (((TaskId) other)).value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
