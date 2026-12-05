package com.codurance.training.tasks.domain;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public final class DayTest {
    @Test
    public void daysWithTheSameDateAreEqual() {
        assertEquals(new Day("2026-12-24"), new Day("2026-12-24"));
    }

    @Test
    public void earlierDaysSortFirst() {
        assertTrue(new Day("2026-01-01").compareTo(new Day("2026-01-02")) < 0);
    }

    @Test
    public void rejectsMalformedDates() {
        try {
            new Day("24/12/2026");
            fail();
        } catch (DomainError expected) {
            assertEquals(ErrorKind.INVALID_DATE, expected.toRecord().kind());
        }
    }
}
