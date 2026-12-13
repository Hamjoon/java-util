package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_remove_12_STest {

    @Test
    public void testRemove() {
        // Create an empty ConcurrentSet
        ConcurrentSet<String> set = new ConcurrentSet<>();

        // Removing from an empty set should return false
        assertFalse("Removing non‑existent element should return false", set.remove("alpha"));

        // Populate the set
        assertTrue("Add should succeed", set.add("alpha"));
        assertTrue("Add should succeed", set.add("beta"));
        assertTrue("Add should succeed", set.add("gamma"));

        // Verify size after additions
        assertEquals("Set should contain three elements", 3, set.size());

        // Remove an existing element
        assertTrue("Removing existing element should return true", set.remove("beta"));
        // Verify the element is no longer present
        assertFalse("Set should no longer contain removed element", set.contains("beta"));
        // Verify size decreased
        assertEquals("Set size should decrement after removal", 2, set.size());

        // Attempt to remove the same element again
        assertFalse("Removing the same element again should return false", set.remove("beta"));

        // Remove remaining elements
        assertTrue("Removing another existing element should return true", set.remove("alpha"));
        assertTrue("Removing last element should return true", set.remove("gamma"));

        // The set should now be empty
        assertTrue("Set should be empty after removing all elements", set.isEmpty());
    }
}
