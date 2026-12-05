package com.codurance.training.tasks.domain;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.fail;

public final class ValueObjectsTest {
    @Test
    public void taskIdsWithTheSameValueAreEqual() {
        assertEquals(new TaskId("7"), new TaskId("7"));
        assertEquals(new TaskId("7").hashCode(), new TaskId("7").hashCode());
        assertNotEquals(new TaskId("7"), new TaskId("8"));
    }

    @Test
    public void taskIdsAcceptLettersAndDigits() {
        assertEquals("Abc123", new TaskId("Abc123").toString());
    }

    @Test
    public void taskIdsRejectSpacesSpecialCharactersAndEmptyText() {
        for (String invalid : new String[] {"", "a b", "a-b", "a_b", "ñ", "a.b", "#1"}) {
            try {
                new TaskId(invalid);
                fail(invalid);
            } catch (DomainError expected) {
                assertEquals(ErrorKind.INVALID_ID, expected.toRecord().kind());
            }
        }
    }

    @Test
    public void projectNamesWithTheSameValueAreEqual() {
        assertEquals(new ProjectName("a"), new ProjectName("a"));
        assertNotEquals(new ProjectName("a"), new ProjectName("b"));
    }
}
