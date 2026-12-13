package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCIHashSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;

/**
 * Tests the protected {@code getNewSet()} method of {@link CompactCIHashSet}.
 * The method is accessed via a concrete subclass that exposes it publicly.
 */
public class CompactCIHashSet_getNewSet_1_STest {

    /**
     * Concrete subclass that makes the protected {@code getNewSet()} method
     * visible for testing.
     */
    private static class TestableCompactCIHashSet<E> extends CompactCIHashSet<E> {
        public Set<E> exposeGetNewSet() {
            return super.getNewSet();
        }
    }

    @Test
    public void testGetNewSet() {
        // Arrange: create a set with a few elements
        TestableCompactCIHashSet<String> set = new TestableCompactCIHashSet<>();
        set.add("Alpha");
        set.add("Beta");
        set.add("Gamma");

        // Act: obtain a new set via the protected method
        Set<String> newSet = set.exposeGetNewSet();

        // Assert 1: the returned set is not null
        assertNotNull("getNewSet() should never return null", newSet);

        // Assert 2: the returned set is initially empty
        assertTrue("A newly created set must be empty", newSet.isEmpty());

        // Assert 3: the returned set is a distinct instance (modifying it does not affect another call)
        newSet.add("Delta");
        Set<String> secondCall = set.exposeGetNewSet();
        assertFalse("Each call to getNewSet() must return a fresh instance", secondCall.contains("Delta"));
        assertTrue("The second call should also be empty", secondCall.isEmpty());

        // Assert 4: the original CompactCIHashSet remains unchanged by operations on the new set
        assertEquals("Original set should still contain its original elements", 3, set.size());
        assertTrue(set.contains("Alpha"));
        assertTrue(set.contains("Beta"));
        assertTrue(set.contains("Gamma"));
        assertFalse(set.contains("Delta"));
    }
}
