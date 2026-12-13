package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_size_19_SBUTest {

    @Test
    public void testSize() {
        // Create an empty ConcurrentNavigableSetNullSafe instance
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();

        // The set should be empty initially
        assertEquals("Initial size should be 0", 0, set.size());

        // Add three distinct elements
        assertTrue(set.add("alpha"));
        assertTrue(set.add("beta"));
        assertTrue(set.add("gamma"));
        assertEquals("Size after adding three distinct elements", 3, set.size());

        // Adding a duplicate element must not change the size
        assertFalse(set.add("alpha"));
        assertEquals("Size should remain unchanged after adding duplicate", 3, set.size());

        // Remove one element and verify the size decreases
        assertTrue(set.remove("beta"));
        assertEquals("Size after removing one element", 2, set.size());

        // Clear the set and verify the size returns to zero
        set.clear();
        assertEquals("Size after clear()", 0, set.size());
    }
}
