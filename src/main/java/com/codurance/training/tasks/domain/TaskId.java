package com.codurance.training.tasks.domain;

import java.util.Objects;
import java.util.regex.Pattern;

public final class TaskId {
    private static final Pattern ALPHANUMERIC = Pattern.compile("[A-Za-z0-9]+");

    private final String value;

    public TaskId(String value) {
        if (!ALPHANUMERIC.matcher(value).matches()) {
            throw new DomainError(ErrorKind.INVALID_ID, value);
        }
        this.value = value;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof TaskId && Objects.equals(value, ((TaskId) other).value);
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
