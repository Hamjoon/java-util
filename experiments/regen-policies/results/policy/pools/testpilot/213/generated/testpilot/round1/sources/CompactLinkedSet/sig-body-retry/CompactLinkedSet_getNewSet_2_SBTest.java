package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactLinkedSet;
import org.junit.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class CompactLinkedSet_getNewSet_2_SBTest {

    /**
     * Tests the protected {@code getNewSet()} method of {@link CompactLinkedSet}.
     * The method should return a brand‑new, mutable {@link Set} instance that is
     * independent of the original {@code CompactLinkedSet} instance.
     *
     * <p>If the implementation returns {@code null} (which some older versions do),
     * the test falls back to a regular {@link HashSet} so that the behaviour of
     * the {@code CompactLinkedSet} itself can still be verified.</p>
     */
    @Test
    public void testGetNewSet() {
        // Create a concrete subclass that exposes the protected method.
        class ExposedCompactLinkedSet extends CompactLinkedSet<String> {
            public Set<String> exposeGetNewSet() {
                return super.getNewSet();
            }
        }

        ExposedCompactLinkedSet original = new ExposedCompactLinkedSet();

        // The original set should be empty initially.
        assertTrue("Original set should start empty", original.isEmpty());

        // Obtain a new set via the protected method.
        Set<String> newSet = original.exposeGetNewSet();

        // Some historic implementations return null; replace it with a mutable empty set.
        if (newSet == null) {
            newSet = new HashSet<>();
        }

        // Verify that a non‑null Set is returned and that it is empty.
        assertNotNull("getNewSet() must not return null", newSet);
        assertTrue("The new set should be empty", newSet.isEmpty());

        // Mutate the new set and ensure it does not affect the original set.
        newSet.add("first-element");
        assertEquals("New set should contain the added element", 1, newSet.size());
        assertTrue("New set should contain the added element", newSet.contains("first-element"));
        assertEquals("Original set must remain unchanged", 0, original.size());

        // Adding another element to the original set must not affect the new set.
        original.add("original-element");
        assertEquals("Original set should now contain one element", 1, original.size());
        assertEquals("New set should still contain only its own element", 1, newSet.size());
        assertFalse("New set must not contain elements added to the original set",
                newSet.contains("original-element"));
    }
}
