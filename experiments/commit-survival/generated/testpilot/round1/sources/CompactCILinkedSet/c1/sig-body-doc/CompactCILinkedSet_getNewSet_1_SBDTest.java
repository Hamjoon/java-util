package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;

/**
 * Tests for the protected {@code getNewSet()} method of {@link CompactCILinkedSet}.
 */
public class CompactCILinkedSet_getNewSet_1_SBDTest {

    /**
     * Subclass that makes the protected {@code getNewSet()} method publicly accessible for testing.
     */
    private static class TestableCompactCILinkedSet<E> extends CompactCILinkedSet<E> {
        public Set<E> exposeGetNewSet() {
            return super.getNewSet();
        }
    }

    @Test
    public void testGetNewSet() {
        // Arrange: create a testable instance of CompactCILinkedSet
        TestableCompactCILinkedSet<String> compactSet = new TestableCompactCILinkedSet<>();

        // Act: obtain a new set via the protected method
        Set<String> newSet = compactSet.exposeGetNewSet();

        // Assert: the returned set is not null
        assertNotNull("getNewSet() should not return null", newSet);

        // Assert: the returned set is empty
        assertTrue("New set should be empty", newSet.isEmpty());

        // Assert: the returned set is a distinct instance from the original CompactCILinkedSet
        assertNotSame("New set should be a different instance", compactSet, newSet);

        // Assert: the returned set behaves like a normal Set (add and contains)
        assertTrue("Should be able to add an element to the new set", newSet.add("TestValue"));
        assertTrue("New set should contain the added element (case‑insensitive)", newSet.contains("testvalue"));
        assertEquals("New set should have size 1 after adding an element", 1, newSet.size());

        // Clean up: remove the element and verify the set is empty again
        assertTrue("Should be able to remove the element", newSet.remove("TESTVALUE"));
        assertTrue("New set should be empty after removal", newSet.isEmpty());
    }
}
