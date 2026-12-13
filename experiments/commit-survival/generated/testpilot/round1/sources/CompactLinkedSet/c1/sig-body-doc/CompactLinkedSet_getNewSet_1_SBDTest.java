package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactLinkedSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.LinkedHashSet;

/**
 * Tests the protected {@code getNewSet()} method of {@link CompactLinkedSet}.
 * The method is accessed via a concrete subclass that makes it public.
 */
public class CompactLinkedSet_getNewSet_1_SBDTest {

    /** Simple subclass that exposes the protected {@code getNewSet()} method. */
    private static class ExposedCompactLinkedSet<E> extends CompactLinkedSet<E> {
        /** Expose the protected method as public for testing. */
        public Set<E> exposeGetNewSet() {
            return super.getNewSet();
        }
    }

    @Test
    public void testGetNewSet() {
        // Create an instance of the subclass (using the default compact size)
        ExposedCompactLinkedSet<Integer> set = new ExposedCompactLinkedSet<>();

        // Invoke the protected method via the public wrapper
        Set<Integer> newSet = set.exposeGetNewSet();

        // The returned set must be non‑null and empty
        assertNotNull("getNewSet() should not return null", newSet);
        assertTrue("The new set should be empty", newSet.isEmpty());

        // It should be a LinkedHashSet (the implementation used by CompactLinkedSet)
        assertTrue("The new set should be a LinkedHashSet",
                newSet instanceof LinkedHashSet);

        // Adding elements to the new set must behave like a normal Set
        assertTrue(newSet.add(1));
        assertTrue(newSet.add(2));
        assertFalse(newSet.add(1)); // duplicate should not be added
        assertEquals("New set should contain exactly 2 distinct elements", 2, newSet.size());
    }
}
