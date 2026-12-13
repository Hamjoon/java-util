package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_isEmpty_4_SUTest {

    @Test
    public void testIsEmpty() {
        // Create an empty CaseInsensitiveSet
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();

        // Initially the set should be empty
        assertTrue("Newly created set must be empty", set.isEmpty());

        // Add an element and verify the set is no longer empty
        set.add("Hello");
        assertFalse("Set should not be empty after adding an element", set.isEmpty());

        // Adding the same element with different case should not change emptiness
        set.add("hello"); // case‑insensitive duplicate
        assertFalse("Set should still not be empty after adding a case‑insensitive duplicate", set.isEmpty());

        // Clear the set and verify it becomes empty again
        set.clear();
        assertTrue("Set should be empty after clear()", set.isEmpty());
    }
}
