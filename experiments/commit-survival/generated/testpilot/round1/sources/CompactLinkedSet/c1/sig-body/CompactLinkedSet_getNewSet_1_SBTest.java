package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactLinkedSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.LinkedHashSet;

/**
 * Tests the protected {@code getNewSet()} method of {@link CompactLinkedSet}.
 * The method is accessed via a package‑local subclass that exposes it publicly.
 */
public class CompactLinkedSet_getNewSet_1_SBTest {

    @Test
    public void testGetNewSet() {
        // Arrange: create a concrete subclass that can call the protected method
        TestSet<Integer> testSet = new TestSet<>();

        // Act: obtain a new Set instance from the protected method
        Set<Integer> newSet = testSet.callGetNewSet();

        // Assert: the returned Set is a LinkedHashSet, is initially empty,
        // and behaves like a normal Set (no duplicate entries).
        assertTrue("Returned set should be a LinkedHashSet", newSet instanceof LinkedHashSet);
        assertTrue("Returned set should be empty initially", newSet.isEmpty());

        // Adding elements should work and duplicates must be ignored
        newSet.add(1);
        newSet.add(2);
        newSet.add(1); // duplicate
        assertEquals("Set should contain only two distinct elements", 2, newSet.size());

        // A subsequent call must return a fresh, independent Set instance
        Set<Integer> anotherSet = testSet.callGetNewSet();
        assertNotSame("Each call should return a new Set instance", newSet, anotherSet);
        assertTrue("The new Set should also be empty", anotherSet.isEmpty());
    }

    /**
     * Simple subclass that lives in the same package, allowing us to expose the
     * protected {@code getNewSet()} method for testing.
     */
    private static class TestSet<E> extends CompactLinkedSet<E> {
        Set<E> callGetNewSet() {
            return super.getNewSet();
        }
    }
}
