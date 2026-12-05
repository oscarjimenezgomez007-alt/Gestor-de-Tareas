package com.codurance.training.tasks.domain;

import java.util.Objects;

public final class Description {
    private final String value;

    public Description(String value) {
        this.value = value;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Description && Objects.equals(value, (((Description) other)).value);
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
