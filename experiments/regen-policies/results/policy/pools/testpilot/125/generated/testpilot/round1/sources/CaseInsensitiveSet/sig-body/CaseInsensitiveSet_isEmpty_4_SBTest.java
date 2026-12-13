package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_isEmpty_4_SBTest {

    @Test
    public void testIsEmpty() {
        // Create an empty CaseInsensitiveSet
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();

        // Initially the set should be empty
        assertTrue("Set should be empty upon creation", set.isEmpty());

        // Add an element (case‑insensitive handling is irrelevant for isEmpty)
        set.add("Hello");

        // After adding an element the set must no longer be empty
        assertFalse("Set should not be empty after adding an element", set.isEmpty());

        // Clear the set
        set.clear();

        // After clearing, the set should be empty again
        assertTrue("Set should be empty after clear()", set.isEmpty());
    }
}
