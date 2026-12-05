package com.codurance.training.tasks.domain;

public final class ErrorRecord {
    private final ErrorKind kind;
    private final String offendingValue;

    public ErrorRecord(ErrorKind kind, String offendingValue) {
        this.kind = kind;
        this.offendingValue = offendingValue;
    }

    public ErrorKind kind() {
        return kind;
    }

    public String offendingValue() {
        return offendingValue;
    }
}
