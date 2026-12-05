package com.codurance.training.tasks.domain;

import java.util.Objects;

public final class ProjectName {
    private final String value;

    public ProjectName(String value) {
        this.value = value;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof ProjectName && Objects.equals(value, (((ProjectName) other)).value);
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
