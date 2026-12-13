package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_remove_10_SDUTest {

    @Test
    public void testRemove() {
        // Create a case‑insensitive set and add elements with mixed case
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.add("Hello"));
        assertTrue(set.add("World"));
        // Adding a duplicate with different case should not increase size
        assertFalse(set.add("hello")); // "Hello" already present (case‑insensitive)

        // Verify initial size
        assertEquals(2, set.size());
        assertTrue(set.contains("HELLO"));
        assertTrue(set.contains("world"));

        // Remove using a different case – should succeed and be case‑insensitive
        boolean removed = set.remove("hELLo");
        assertTrue("Removal should return true for existing element", removed);
        assertEquals(1, set.size());
        assertFalse(set.contains("hello"));
        assertFalse(set.contains("HELLO"));

        // Removing an element that is not present should return false
        boolean notRemoved = set.remove("nonexistent");
        assertFalse("Removal should return false when element is absent", notRemoved);
        assertEquals(1, set.size());

        // Remove the remaining element using exact case
        assertTrue(set.remove("World"));
        assertTrue(set.isEmpty());

        // Verify that removing a non‑String object does not affect the set
        set.add("Test");
        assertEquals(1, set.size());
        assertFalse(set.remove(123)); // Integer not present
        assertEquals(1, set.size());
        assertTrue(set.contains("test"));
    }
}
