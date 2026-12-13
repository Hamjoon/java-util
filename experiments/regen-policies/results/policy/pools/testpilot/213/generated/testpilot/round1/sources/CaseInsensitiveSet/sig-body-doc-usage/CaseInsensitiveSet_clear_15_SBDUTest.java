package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_clear_15_SBDUTest {

    @Test
    public void testClear() {
        // Create a case‑insensitive set and populate it with mixed‑case strings
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.isEmpty());

        set.add("Hello");
        set.add("World");
        set.add("HELLO"); // duplicate in different case, should not increase size

        // Verify size and case‑insensitive containment before clear
        assertEquals(2, set.size());
        assertTrue(set.contains("hello"));
        assertTrue(set.contains("WORLD"));
        assertFalse(set.contains("foo"));

        // Clear the set
        set.clear();

        // After clear the set must be empty and size zero
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());

        // No element should be found after clear
        assertFalse(set.contains("hello"));
        assertFalse(set.contains("world"));

        // Clearing an already empty set should be a no‑op and not throw
        set.clear();
        assertTrue(set.isEmpty());

        // The set should still be functional after being cleared
        set.add("NewElement");
        assertEquals(1, set.size());
        assertTrue(set.contains("newelement"));
        assertFalse(set.contains("hello"));
    }
}
