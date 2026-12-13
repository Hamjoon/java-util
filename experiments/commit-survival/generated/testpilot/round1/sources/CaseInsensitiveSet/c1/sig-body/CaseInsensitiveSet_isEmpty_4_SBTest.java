package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_isEmpty_4_SBTest {

    @Test
    public void testIsEmpty() {
        // Create an empty CaseInsensitiveSet
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();

        // The set should be empty initially
        assertTrue("Newly created set must be empty", set.isEmpty());

        // Add an element (case‑insensitive handling is irrelevant for isEmpty, but we use a string)
        set.add("Hello");

        // After adding an element the set must not be empty
        assertFalse("Set should not be empty after adding an element", set.isEmpty());

        // Remove the element
        set.remove("hello"); // using different case to verify case‑insensitivity of removal

        // The set should be empty again
        assertTrue("Set should be empty after removing the only element", set.isEmpty());
    }
}
