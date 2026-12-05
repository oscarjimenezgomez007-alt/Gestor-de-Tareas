package com.codurance.training.tasks.domain;

public final class DomainError extends RuntimeException {
    private final ErrorKind kind;
    private final Object offending;

    DomainError(ErrorKind kind, Object offending) {
        super(kind.name());
        this.kind = kind;
        this.offending = offending;
    }

    public ErrorRecord toRecord() {
        return new ErrorRecord(kind, offending.toString());
    }
}
