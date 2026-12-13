package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_isEmpty_4_SBDTest {

    @Test
    public void testIsEmpty() {
        // Create a new, empty CaseInsensitiveSet
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();

        // The set should be empty immediately after construction
        assertTrue("Newly created set must be empty", set.isEmpty());

        // Add a single element
        set.add("Hello");

        // After adding an element, the set must no longer be empty
        assertFalse("Set should not be empty after adding an element", set.isEmpty());

        // Adding the same string with different case should not change emptiness
        set.add("hello"); // case‑insensitive duplicate
        assertFalse("Set should still not be empty after adding a case‑insensitive duplicate", set.isEmpty());

        // Clear the set and verify it becomes empty again
        set.clear();
        assertTrue("Set should be empty after clear()", set.isEmpty());
    }
}
