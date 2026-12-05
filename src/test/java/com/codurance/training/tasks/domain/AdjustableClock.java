package com.codurance.training.tasks.domain;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

final class AdjustableClock extends Clock {
    private Instant now;

    AdjustableClock(String isoInstant) {
        this.now = Instant.parse(isoInstant);
    }

    void setTo(String isoInstant) {
        this.now = Instant.parse(isoInstant);
    }

    @Override
    public ZoneId getZone() {
        return ZoneOffset.UTC;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return this;
    }

    @Override
    public Instant instant() {
        return now;
    }
}
