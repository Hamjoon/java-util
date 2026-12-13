package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_remove_10_SBUTest {

    @Test
    public void testRemove() {
        // Create a case‑insensitive set and populate it
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue("add should succeed for a new element", set.add("Hello"));
        assertTrue("add should succeed for another new element", set.add("World"));

        // Adding the same word with different case must not change the set
        assertFalse("add should fail for a case‑insensitive duplicate", set.add("hello"));
        assertEquals("size must be 2 after duplicate add attempt", 2, set.size());

        // Remove using a different case – should succeed and return true
        boolean removedHello = set.remove("HELLO");
        assertTrue("remove must return true when element exists (case‑insensitive)", removedHello);
        assertFalse("set must no longer contain the removed element (any case)", set.contains("hello"));
        assertEquals("size must be 1 after removal", 1, set.size());

        // Attempt to remove a non‑existent element – must return false
        boolean removedNonExistent = set.remove("nonexistent");
        assertFalse("remove must return false when element does not exist", removedNonExistent);
        assertEquals("size must remain unchanged after failed removal", 1, set.size());

        // Remove the remaining element using its original case
        assertTrue("remove must return true for the existing element", set.remove("World"));
        assertTrue("set must be empty after removing all elements", set.isEmpty());
    }
}
