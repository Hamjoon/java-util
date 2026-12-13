package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_size_1_STest {

    @Test
    public void testSize() {
        // Create an empty CompactSet and verify its initial size
        CompactSet<Integer> set = new CompactSet<>();
        assertEquals("Newly created set should be empty", 0, set.size());

        // Add distinct elements and verify size increments correctly
        set.add(10);
        set.add(20);
        set.add(30);
        assertEquals("Set should contain three distinct elements", 3, set.size());

        // Adding a duplicate element must not change the size
        boolean addedDuplicate = set.add(20);
        assertFalse("Adding a duplicate should return false", addedDuplicate);
        assertEquals("Size should remain unchanged after adding duplicate", 3, set.size());

        // Remove an element and verify size decrements
        boolean removed = set.remove(10);
        assertTrue("Existing element should be removed successfully", removed);
        assertEquals("Size should decrement after removal", 2, set.size());

        // Removing a non‑existent element must not affect the size
        boolean removedNonExistent = set.remove(99);
        assertFalse("Removing a non‑existent element should return false", removedNonExistent);
        assertEquals("Size should stay the same after attempting to remove non‑existent element", 2, set.size());
    }
}
