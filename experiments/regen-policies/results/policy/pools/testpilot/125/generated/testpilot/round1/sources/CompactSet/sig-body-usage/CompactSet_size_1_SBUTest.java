package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_size_1_SBUTest {

    @Test
    public void testSize() {
        // Create an empty CompactSet and verify initial size
        CompactSet<Integer> set = new CompactSet<>();
        assertEquals("Newly created set should be empty", 0, set.size());

        // Add a single element and verify size increments
        set.add(10);
        assertEquals("Size should be 1 after adding one element", 1, set.size());

        // Add multiple distinct elements
        set.add(20);
        set.add(30);
        assertEquals("Size should be 3 after adding three distinct elements", 3, set.size());

        // Adding a duplicate element must not change the size
        boolean added = set.add(20);
        assertFalse("Adding a duplicate should return false", added);
        assertEquals("Size should remain 3 after attempting to add duplicate", 3, set.size());

        // Remove an existing element and verify size decrements
        boolean removed = set.remove(10);
        assertTrue("Existing element should be removed successfully", removed);
        assertEquals("Size should be 2 after removing one element", 2, set.size());

        // Removing a non‑existent element must not affect size
        removed = set.remove(99);
        assertFalse("Removing a non‑existent element should return false", removed);
        assertEquals("Size should remain 2 after attempting to remove non‑existent element", 2, set.size());

        // Clear the set and verify size returns to zero
        set.clear();
        assertEquals("Size should be 0 after clear()", 0, set.size());
    }
}
