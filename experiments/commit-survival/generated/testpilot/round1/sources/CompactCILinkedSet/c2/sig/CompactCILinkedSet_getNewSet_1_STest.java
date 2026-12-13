package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCILinkedSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;

/**
 * Test for the protected {@code getNewSet()} method of {@link CompactCILinkedSet}.
 */
public class CompactCILinkedSet_getNewSet_1_STest {

    /**
     * Subclass that exposes the protected {@code getNewSet()} method for testing.
     */
    private static class TestableCompactCILinkedSet<E> extends CompactCILinkedSet<E> {
        public Set<E> exposeGetNewSet() {
            return super.getNewSet();
        }
    }

    @Test
    public void testGetNewSet() {
        // Arrange: create a testable instance of the set
        TestableCompactCILinkedSet<String> compactSet = new TestableCompactCILinkedSet<>();

        // Act: obtain two new sets via the protected method
        Set<String> firstNewSet = compactSet.exposeGetNewSet();
        Set<String> secondNewSet = compactSet.exposeGetNewSet();

        // Assert: the returned sets are non‑null and empty
        assertNotNull("First new set should not be null", firstNewSet);
        assertTrue("First new set should be empty", firstNewSet.isEmpty());

        assertNotNull("Second new set should not be null", secondNewSet);
        assertTrue("Second new set should be empty", secondNewSet.isEmpty());

        // Assert: each call returns a distinct Set instance
        assertNotSame("Each call to getNewSet should return a new Set instance", firstNewSet, secondNewSet);

        // Assert: modifications to the returned set do not affect the original CompactCILinkedSet
        firstNewSet.add("testElement");
        assertFalse("Original CompactCILinkedSet should not contain elements added to the new Set",
                compactSet.contains("testElement"));
    }
}
