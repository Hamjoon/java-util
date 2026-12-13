package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_isEmpty_4_SDTest {

    @Test
    public void testIsEmpty() {
        // Create an empty CaseInsensitiveSet
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();

        // The set should be empty initially
        assertTrue("Newly created set must be empty", set.isEmpty());

        // Add an element (case‑insensitive handling is irrelevant for emptiness)
        set.add("Hello");

        // After adding an element the set must no longer be empty
        assertFalse("Set with one element must not be empty", set.isEmpty());

        // Clear the set
        set.clear();

        // After clearing, the set should be empty again
        assertTrue("Set should be empty after clear()", set.isEmpty());

        // Add a string with mixed case and verify emptiness again
        set.add("TeSt");
        assertFalse("Set with a mixed‑case element must not be empty", set.isEmpty());

        // Remove the element using a different case to ensure case‑insensitive removal works
        set.remove("test");
        assertTrue("Set should be empty after removing the only element (case‑insensitive)", set.isEmpty());
    }
}
