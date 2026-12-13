package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_isEmpty_4_SDUTest {

    @Test
    public void testIsEmpty() {
        // Create a new, empty CaseInsensitiveSet
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();

        // Initially the set must be empty
        assertTrue("Newly created set should be empty", set.isEmpty());

        // Add an element – the set should no longer be empty
        set.add("Hello");
        assertFalse("Set should not be empty after adding an element", set.isEmpty());

        // Adding the same word with different case must not change emptiness
        set.add("HELLO");
        assertFalse("Set should still not be empty after adding a case‑insensitive duplicate", set.isEmpty());
        assertEquals("Set size should remain 1 after case‑insensitive duplicate add", 1, set.size());

        // Remove the element using a different case – the set should become empty again
        set.remove("hElLo");
        assertTrue("Set should be empty after removing the only element (case‑insensitive)", set.isEmpty());

        // Verify clear works on a non‑empty set
        set.add("World");
        set.add("Java");
        assertFalse("Set should not be empty after adding two distinct elements", set.isEmpty());
        set.clear();
        assertTrue("Set should be empty after clear()", set.isEmpty());
    }
}
