package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_remove_12_SBTest {

    @Test
    public void testRemove() {
        // Create an empty ConcurrentSet
        ConcurrentSet<String> set = new ConcurrentSet<>();

        // Removing from an empty set should return false
        assertFalse("Removing non‑existent element from empty set must return false", set.remove("a"));

        // Populate the set
        assertTrue("Add should succeed for 'a'", set.add("a"));
        assertTrue("Add should succeed for 'b'", set.add("b"));
        assertEquals("Set size should be 2 after two adds", 2, set.size());

        // Remove an existing element
        assertTrue("Removing existing element 'a' must return true", set.remove("a"));
        // Verify the element is really gone
        assertFalse("Set must no longer contain 'a' after removal", set.contains("a"));
        assertEquals("Set size should be 1 after removing one element", 1, set.size());

        // Attempt to remove an element that is not present
        assertFalse("Removing non‑existent element 'c' must return false", set.remove("c"));

        // Removing null should behave consistently (ConcurrentSet does not allow nulls)
        assertFalse("Removing null should return false", set.remove(null));
    }
}
