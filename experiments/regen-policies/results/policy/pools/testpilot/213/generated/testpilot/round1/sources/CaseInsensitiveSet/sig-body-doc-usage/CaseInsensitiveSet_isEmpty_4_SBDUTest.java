package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_isEmpty_4_SBDUTest {

    @Test
    public void testIsEmpty() {
        // Create an empty CaseInsensitiveSet
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();

        // Initially the set must be empty
        assertTrue("Newly created set should be empty", set.isEmpty());

        // Add an element and verify the set is no longer empty
        set.add("Hello");
        assertFalse("Set should not be empty after adding an element", set.isEmpty());

        // Remove the element using a different case and verify emptiness again
        set.remove("hello"); // case‑insensitive removal
        assertTrue("Set should be empty after removing the only element (case‑insensitive)", set.isEmpty());

        // Add two strings that differ only by case; the set should still contain one element
        set.add("World");
        set.add("world"); // duplicate in case‑insensitive view
        assertFalse("Set should not be empty after adding a case‑insensitive duplicate", set.isEmpty());

        // Clear the set and verify it becomes empty
        set.clear();
        assertTrue("Set should be empty after clear()", set.isEmpty());
    }
}
