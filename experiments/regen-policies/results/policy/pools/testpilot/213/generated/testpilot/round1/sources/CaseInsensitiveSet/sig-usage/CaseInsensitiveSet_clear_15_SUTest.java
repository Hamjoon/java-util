package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_clear_15_SUTest {

    @Test
    public void testClear() {
        // Create a new case‑insensitive set
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();

        // Verify it starts empty
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());

        // Add a few elements, including a duplicate with different case
        set.add("Hello");
        set.add("World");
        set.add("hello"); // should be considered duplicate of "Hello"

        // Verify size reflects case‑insensitive uniqueness
        assertEquals(2, set.size());
        assertTrue(set.contains("HELLO"));
        assertTrue(set.contains("world"));

        // Clear the set
        set.clear();

        // After clear the set must be empty and contain no elements
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
        assertFalse(set.contains("hello"));
        assertFalse(set.contains("world"));

        // Clearing an already empty set should remain a no‑op
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());

        // The set should be reusable after clear
        set.add("New");
        assertEquals(1, set.size());
        assertTrue(set.contains("new"));
    }
}
