package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCIHashSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;

/**
 * Tests the protected {@code getNewSet()} method of {@link CompactCIHashSet}.
 * The test uses a concrete subclass that exposes the method as public.
 */
public class CompactCIHashSet_getNewSet_1_SBTest {

    /**
     * Subclass that makes {@code getNewSet()} accessible for testing.
     *
     * @param <E> the element type
     */
    private static class TestableCompactCIHashSet<E> extends CompactCIHashSet<E> {
        public Set<E> exposeGetNewSet() {
            return super.getNewSet();
        }
    }

    @Test
    public void testGetNewSet() {
        // Arrange: create a testable instance of CompactCIHashSet for Strings
        TestableCompactCIHashSet<String> ciHashSet = new TestableCompactCIHashSet<>();

        // Act: obtain a new set via the protected method
        Set<String> newSet = ciHashSet.exposeGetNewSet();

        // Assert: the set is non‑null and initially empty
        assertNotNull("getNewSet() should not return null", newSet);
        assertTrue("New set should be empty initially", newSet.isEmpty());

        // The returned set should be case‑insensitive. Add a mixed‑case element.
        newSet.add("TeSt");

        // Verify that the set contains the same element regardless of case
        assertTrue("Set should contain 'test' (lowercase)", newSet.contains("test"));
        assertTrue("Set should contain 'TEST' (uppercase)", newSet.contains("TEST"));
        assertTrue("Set should contain 'TeSt' (original case)", newSet.contains("TeSt"));

        // Verify that removal is also case‑insensitive
        assertTrue("Removal of 'TEST' should succeed", newSet.remove("TEST"));
        assertTrue("Set should be empty after removal", newSet.isEmpty());
    }
}
