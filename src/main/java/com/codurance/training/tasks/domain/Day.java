package com.codurance.training.tasks.domain;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public final class Day implements Comparable<Day> {
    private final LocalDate date;

    public Day(String isoDate) {
        this.date = parse(isoDate);
    }

    public static Day today(Clock clock) {
        return new Day(LocalDate.now(clock));
    }

    private Day(LocalDate date) {
        this.date = date;
    }

    private static LocalDate parse(String isoDate) {
        try {
            return LocalDate.parse(isoDate);
        } catch (DateTimeParseException e) {
            throw new DomainError(ErrorKind.INVALID_DATE, isoDate);
        }
    }

    @Override
    public int compareTo(Day other) {
        return date.compareTo(other.date);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Day && date.equals(((Day) other).date);
    }

    @Override
    public int hashCode() {
        return date.hashCode();
    }

    @Override
    public String toString() {
        return date.toString();
    }
}
