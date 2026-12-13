package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_clear_15_SBDUTest {

    @Test
    public void testClear() {
        // Create a case‑insensitive set and populate it with mixed‑case strings
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("banana");
        set.add("Cherry");

        // Verify the set contains the expected number of elements
        assertEquals("Initial size should be 3", 3, set.size());

        // Verify case‑insensitive containment works before clearing
        assertTrue("Should contain 'apple' irrespective of case", set.contains("apple"));
        assertTrue("Should contain 'BANANA' irrespective of case", set.contains("BANANA"));
        assertTrue("Should contain 'cHeRrY' irrespective of case", set.contains("cHeRrY"));

        // Clear the set
        set.clear();

        // After clear the set must be empty
        assertTrue("Set should be empty after clear()", set.isEmpty());
        assertEquals("Size should be 0 after clear()", 0, set.size());

        // No element should be reported as contained
        assertFalse("Should not contain 'apple' after clear()", set.contains("apple"));
        assertFalse("Should not contain 'BANANA' after clear()", set.contains("BANANA"));

        // Adding new elements after clear should work normally
        set.add("date");
        assertEquals("Size should be 1 after adding a new element", 1, set.size());
        assertTrue("Should contain 'DATE' irrespective of case after re‑adding", set.contains("DATE"));
    }
}
