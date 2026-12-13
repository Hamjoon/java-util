package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCIHashSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;

/**
 * Tests the protected {@code getNewSet()} method of {@link CompactCIHashSet}.
 * The method is accessed via a concrete subclass that exposes it publicly.
 */
public class CompactCIHashSet_getNewSet_1_SBTest {

    /** Simple subclass that makes {@code getNewSet()} visible for testing. */
    private static class TestCompactCIHashSet extends CompactCIHashSet<String> {
        /** Exposes the protected method as public. */
        public Set<String> exposeGetNewSet() {
            return super.getNewSet();
        }
    }

    @Test
    public void testGetNewSet() {
        // Arrange: create an instance of the test subclass.
        TestCompactCIHashSet set = new TestCompactCIHashSet();

        // Act: obtain a fresh set via the protected method.
        Set<String> newSet = set.exposeGetNewSet();

        // Assert: the returned set must be empty initially.
        assertTrue("New set should be empty", newSet.isEmpty());

        // The set should behave case‑insensitively.
        newSet.add("Hello");
        assertEquals("Set should contain exactly one element", 1, newSet.size());

        // Different case should be considered the same element.
        assertTrue("Contains should be case‑insensitive (lowercase)", newSet.contains("hello"));
        assertTrue("Contains should be case‑insensitive (uppercase)", newSet.contains("HELLO"));

        // Adding a duplicate with different case must not increase size.
        newSet.add("hElLo");
        assertEquals("Adding duplicate (different case) must not change size", 1, newSet.size());

        // Removal should also be case‑insensitive.
        assertTrue("Removal should succeed regardless of case", newSet.remove("HeLLo"));
        assertTrue("Set should be empty after removal", newSet.isEmpty());
    }
}
