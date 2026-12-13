package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_isEmpty_4_STest {

    @Test
    public void testIsEmpty() {
        // Create an empty CaseInsensitiveSet
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();

        // The set should report as empty initially
        assertTrue("Newly created set must be empty", set.isEmpty());

        // Add an element (case-insensitive handling is irrelevant for emptiness)
        set.add("example");

        // After adding an element, the set must no longer be empty
        assertFalse("Set should not be empty after adding an element", set.isEmpty());

        // Remove the element
        set.remove("example");

        // After removal, the set should be empty again
        assertTrue("Set should be empty after removing the only element", set.isEmpty());
    }
}
