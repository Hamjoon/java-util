package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.HashSet;

/**
 * Tests the protected {@code getNewSet()} method of {@link CompactSet}.
 * The test class resides in the same package, therefore it can invoke the
 * protected method directly.
 */
public class CompactSet_getNewSet_8_SDTest {

    @Test
    public void testGetNewSet() {
        // Create a CompactSet with a very small compact size so that the
        // internal switch to a regular Set would be triggered quickly.
        // Use explicit generic type arguments for compatibility with older Java versions.
        CompactSet<Integer> compactSet = new CompactSet<Integer>(2);

        // Invoke the protected method directly (package access permits this).
        Set<Integer> newSet = compactSet.getNewSet();

        // The returned set must be non‑null.
        assertNotNull("getNewSet() should never return null", newSet);

        // It must be empty – a brand‑new collection.
        assertTrue("The new set must be empty", newSet.isEmpty());
        assertEquals("The new set size must be 0", 0, newSet.size());

        // The implementation used by CompactSet for the backing set is a HashSet.
        // Verify that the concrete type matches the expectation.
        assertTrue("CompactSet should use a HashSet as its backing set",
                newSet instanceof HashSet);

        // Adding elements to the returned set must not affect the original CompactSet.
        newSet.add(42);
        assertFalse("Adding to the new set must not affect the CompactSet",
                compactSet.contains(42));
        assertEquals("The new set should contain exactly one element after add",
                1, newSet.size());
    }
}
