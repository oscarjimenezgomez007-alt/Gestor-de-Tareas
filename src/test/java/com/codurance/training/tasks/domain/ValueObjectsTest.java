package com.codurance.training.tasks.domain;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

public final class ValueObjectsTest {
    @Test
    public void taskIdsWithTheSameValueAreEqual() {
        assertEquals(new TaskId("7"), new TaskId("7"));
        assertEquals(new TaskId("7").hashCode(), new TaskId("7").hashCode());
        assertNotEquals(new TaskId("7"), new TaskId("8"));
    }

    @Test
    public void projectNamesWithTheSameValueAreEqual() {
        assertEquals(new ProjectName("a"), new ProjectName("a"));
        assertNotEquals(new ProjectName("a"), new ProjectName("b"));
    }
}
