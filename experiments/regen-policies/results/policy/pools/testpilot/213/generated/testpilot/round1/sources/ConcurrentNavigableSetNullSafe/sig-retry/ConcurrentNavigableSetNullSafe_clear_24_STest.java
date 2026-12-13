package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_clear_24_STest {

    @Test
    public void testClear() {
        // Create a null‑safe concurrent navigable set for Strings
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();

        // Initially the set must be empty
        assertTrue("Set should start empty", set.isEmpty());

        // Add a couple of non‑null elements and a null (which is accepted but not stored)
        assertTrue(set.add("alpha"));
        assertTrue(set.add("beta"));
        // The implementation returns true for a null add, but the null value is not retained
        assertTrue(set.add(null));

        // Verify that only the two non‑null elements are present
        assertEquals("Set should contain exactly 2 elements", 2, set.size());
        assertTrue(set.contains("alpha"));
        assertTrue(set.contains("beta"));
        assertFalse(set.contains(null));

        // Clear the set
        set.clear();

        // After clear the set must be empty again
        assertTrue("Set should be empty after clear()", set.isEmpty());
        assertEquals("Size should be 0 after clear()", 0, set.size());

        // Adding a null after clear must still be accepted (but not stored)
        assertTrue(set.add(null));
        assertTrue("Set should remain empty after adding null post‑clear", set.isEmpty());

        // Adding a new non‑null element after clear should work normally
        assertTrue(set.add("gamma"));
        assertEquals("Set should contain exactly 1 element after adding post‑clear", 1, set.size());
        assertTrue(set.contains("gamma"));
    }
}
