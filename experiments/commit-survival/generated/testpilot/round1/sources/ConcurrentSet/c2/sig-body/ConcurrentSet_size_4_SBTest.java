package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_size_4_SBTest {

    @Test
    public void testSize() {
        // Create an empty ConcurrentSet and verify its initial size
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertEquals("Empty set should have size 0", 0, set.size());

        // Add a few distinct elements and verify the size increments correctly
        assertTrue(set.add("alpha"));
        assertEquals(1, set.size());

        assertTrue(set.add("beta"));
        assertEquals(2, set.size());

        assertTrue(set.add("gamma"));
        assertEquals(3, set.size());

        // Adding a duplicate element must not change the size
        assertFalse(set.add("alpha"));
        assertEquals("Adding duplicate should not increase size", 3, set.size());

        // Remove an element and verify the size decrements
        assertTrue(set.remove("beta"));
        assertEquals(2, set.size());

        // Removing a non‑existent element must leave the size unchanged
        assertFalse(set.remove("delta"));
        assertEquals("Removing non‑existent element should not change size", 2, set.size());

        // Clear the set and verify size returns to zero
        set.clear();
        assertEquals("After clear, size should be 0", 0, set.size());
    }
}
