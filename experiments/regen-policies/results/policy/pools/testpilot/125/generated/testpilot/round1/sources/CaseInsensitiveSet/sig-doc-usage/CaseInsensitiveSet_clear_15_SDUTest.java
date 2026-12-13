package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_clear_15_SDUTest {

    @Test
    public void testClear() {
        // Create a case‑insensitive set and populate it
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Hello");
        set.add("World");
        set.add("HELLO"); // duplicate in different case, should not increase size

        // Verify initial state
        assertEquals("Set should contain 2 unique elements", 2, set.size());
        assertTrue("Set should contain 'hello' (case‑insensitive)", set.contains("hello"));
        assertTrue("Set should contain 'WORLD' (case‑insensitive)", set.contains("WORLD"));
        assertFalse("Set should not be empty before clear", set.isEmpty());

        // Clear the set
        set.clear();

        // Verify that the set is empty after clear
        assertEquals("Set size should be 0 after clear", 0, set.size());
        assertTrue("Set should be empty after clear", set.isEmpty());
        assertFalse("Set should not contain any element after clear", set.contains("hello"));
        assertFalse("Set should not contain any element after clear", set.contains("world"));

        // Ensure the set can be reused after clear
        set.add("NewElement");
        assertEquals("Set should contain 1 element after adding post‑clear", 1, set.size());
        assertTrue("Set should contain the newly added element", set.contains("newelement"));
    }
}
