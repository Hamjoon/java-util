package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_remove_12_SBUTest {

    @Test
    public void testRemove() {
        // Create a new ConcurrentSet and populate it
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertTrue(set.add("alpha"));
        assertTrue(set.add("beta"));
        assertTrue(set.add("gamma"));

        // Verify initial size
        assertEquals(3, set.size());

        // Remove an existing element and verify the return value and state
        assertTrue("remove should return true for an existing element", set.remove("beta"));
        assertFalse("set should no longer contain the removed element", set.contains("beta"));
        assertEquals("size should decrease after successful removal", 2, set.size());

        // Attempt to remove a non‑existent element
        assertFalse("remove should return false when element is not present", set.remove("delta"));
        assertEquals("size should remain unchanged after failed removal", 2, set.size());

        // Remove another existing element
        assertTrue(set.remove("alpha"));
        assertFalse(set.contains("alpha"));
        assertEquals(1, set.size());

        // Remove the last element
        assertTrue(set.remove("gamma"));
        assertTrue("set should be empty after removing all elements", set.isEmpty());

        // Removing from an empty set should return false
        assertFalse(set.remove("any"));
    }
}
