package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_isEmpty_4_SBDUTest {

    @Test
    public void testIsEmpty() {
        // Create a new set – it should be empty.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue("Newly created set must be empty", set.isEmpty());

        // Add an element (case‑insensitive handling is irrelevant for emptiness).
        set.add("Hello");
        assertFalse("Set with one element must not be empty", set.isEmpty());

        // Remove the element using a different case to verify case‑insensitivity works.
        set.remove("hello");
        assertTrue("Set should be empty after removing the only element (case‑insensitive)", set.isEmpty());

        // Add two distinct elements and clear the set.
        set.add("Foo");
        set.add("Bar");
        assertFalse("Set with multiple elements must not be empty", set.isEmpty());
        set.clear();
        assertTrue("Set must be empty after clear()", set.isEmpty());
    }
}
