package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCIHashSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;

/**
 * Tests the protected {@code getNewSet()} method of {@link CompactCIHashSet}.
 * The method is accessed via a concrete subclass that exposes it publicly.
 */
public class CompactCIHashSet_getNewSet_1_SBDTest {

    /**
     * Subclass that makes {@code getNewSet()} visible for testing.
     */
    private static class TestableCompactCIHashSet extends CompactCIHashSet<String> {
        TestableCompactCIHashSet() {
            super();
        }

        /** Exposes the protected method for the test. */
        public Set<String> exposeGetNewSet() {
            return super.getNewSet();
        }
    }

    @Test
    public void testGetNewSet() {
        // Arrange: create a testable instance of CompactCIHashSet
        TestableCompactCIHashSet original = new TestableCompactCIHashSet();

        // Act: obtain a new set via the protected method
        Set<String> newSet = original.exposeGetNewSet();

        // Assert: the returned set is not null and is empty
        assertNotNull("getNewSet() should not return null", newSet);
        assertTrue("New set should be empty initially", newSet.isEmpty());

        // Assert: the new set is a distinct instance from the original set
        assertNotSame("New set should be a different instance from the original set",
                original, newSet);

        // Assert: the set is case‑insensitive – adding "Hello" and "hello" results in size 1
        newSet.add("Hello");
        assertEquals("Set should contain one element after adding \"Hello\"", 1, newSet.size());

        newSet.add("hello"); // same value, different case
        assertEquals("Set should still contain one element after adding case‑variant \"hello\"",
                1, newSet.size());

        // Clean‑up: ensure the set still reports the element correctly irrespective of case
        assertTrue("Set should contain \"HELLO\" (case‑insensitive lookup)", newSet.contains("HELLO"));
    }
}
