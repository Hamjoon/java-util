package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_clear_15_SBUTest {

    @Test
    public void testClear() {
        // Create a case‑insensitive set and populate it with a few values
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("banana");
        set.add("Cherry");
        set.add("APPLE");   // duplicate in different case, should not increase size

        // Verify initial state
        assertEquals("Set should contain 3 unique elements", 3, set.size());
        assertTrue(set.contains("apple"));
        assertTrue(set.contains("BANANA"));
        assertTrue(set.contains("cherry"));
        assertFalse(set.isEmpty());

        // Clear the set
        set.clear();

        // Verify that the set is now empty
        assertEquals("Set should be empty after clear()", 0, set.size());
        assertTrue("isEmpty() should return true after clear()", set.isEmpty());
        assertFalse("contains() should return false for previously added element", set.contains("apple"));
        assertFalse("contains() should return false for previously added element", set.contains("BANANA"));
        assertFalse("contains() should return false for previously added element", set.contains("Cherry"));

        // Ensure that the set can be reused after clear
        set.add("date");
        assertEquals("Set should contain 1 element after adding post‑clear", 1, set.size());
        assertTrue(set.contains("DATE"));
    }
}
