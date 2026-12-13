package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_remove_10_STest {

    @Test
    public void testRemove() {
        // Create a new case‑insensitive set and populate it
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue("Should add first element", set.add("Hello"));
        assertTrue("Should add second element", set.add("World"));

        // Adding the same value with different case must be ignored (set stays unchanged)
        assertFalse("Duplicate (case‑insensitive) add must return false", set.add("hello"));
        assertEquals("Set size should still be 2", 2, set.size());

        // Remove using a different case – should succeed and return true
        assertTrue("Removing with different case must succeed", set.remove("HELLO"));
        // The element is no longer present, regardless of case
        assertFalse("Set should no longer contain 'hello' after removal", set.contains("hello"));
        // Size must have decreased
        assertEquals("Set size should be 1 after removal", 1, set.size());

        // Attempt to remove a non‑existent element – should return false and not affect the set
        assertFalse("Removing a non‑existent element must return false", set.remove("nonexistent"));
        assertEquals("Set size must remain unchanged after failed removal", 1, set.size());

        // Remove the remaining element (case‑insensitively)
        assertTrue("Removing the last element must succeed", set.remove("world"));
        // The set should now be empty
        assertTrue("Set should be empty after removing all elements", set.isEmpty());
    }
}
