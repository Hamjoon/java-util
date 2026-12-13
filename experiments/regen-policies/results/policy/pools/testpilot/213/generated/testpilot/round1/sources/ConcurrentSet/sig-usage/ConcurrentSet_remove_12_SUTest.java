package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_remove_12_SUTest {

    @Test
    public void testRemove() {
        // Create a new ConcurrentSet and populate it
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertTrue(set.isEmpty());

        // Add elements
        assertTrue(set.add("alpha"));
        assertTrue(set.add("beta"));
        assertTrue(set.add("gamma"));
        assertEquals(3, set.size());

        // Remove an existing element
        boolean removed = set.remove("beta");
        assertTrue("remove should return true for an existing element", removed);
        assertEquals("size should decrease after removal", 2, set.size());
        assertFalse("set should no longer contain the removed element", set.contains("beta"));

        // Attempt to remove the same element again
        boolean removedAgain = set.remove("beta");
        assertFalse("remove should return false when element is not present", removedAgain);
        assertEquals("size should remain unchanged after failed removal", 2, set.size());

        // Remove another existing element
        assertTrue(set.remove("alpha"));
        assertFalse(set.contains("alpha"));
        assertEquals(1, set.size());

        // Remove the last element
        assertTrue(set.remove("gamma"));
        assertTrue("set should be empty after removing all elements", set.isEmpty());

        // Removing from an empty set should return false
        assertFalse(set.remove("nonexistent"));
    }
}
