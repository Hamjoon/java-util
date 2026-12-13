package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_isEmpty_4_SBDTest {

    @Test
    public void testIsEmpty() {
        // Create a new, empty CaseInsensitiveSet
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();

        // The set should report being empty immediately after construction
        assertTrue("A newly created set must be empty", set.isEmpty());

        // Add an element and verify the set is no longer empty
        set.add("Hello");
        assertFalse("Set should not be empty after adding an element", set.isEmpty());

        // Adding the same string with different case must not change emptiness
        set.add("hello");
        assertFalse("Set should still not be empty after adding a case‑insensitive duplicate", set.isEmpty());

        // Remove the element (case‑insensitively) and verify the set becomes empty again
        set.remove("HELLO");
        assertTrue("Set should be empty after removing its only element", set.isEmpty());
    }
}
