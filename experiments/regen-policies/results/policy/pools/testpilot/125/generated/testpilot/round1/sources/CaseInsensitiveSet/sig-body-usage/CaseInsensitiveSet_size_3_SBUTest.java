package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_size_3_SBUTest {

    @Test
    public void testSize() {
        // Create an empty case‑insensitive set
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();

        // Initially the set should be empty
        assertEquals("Initial size should be 0", 0, set.size());

        // Add a first element and verify size increments
        set.add("Hello");
        assertEquals("Size after adding one element", 1, set.size());

        // Add a second, distinct element
        set.add("world");
        assertEquals("Size after adding second distinct element", 2, set.size());

        // Adding a case‑insensitive duplicate must NOT increase the size
        set.add("HELLO");
        assertEquals("Size should remain unchanged when adding a case‑insensitive duplicate", 2, set.size());

        // Removal should be case‑insensitive as well
        set.remove("hello");
        assertEquals("Size after removing the element (case‑insensitive)", 1, set.size());

        // Clearing the set resets the size to zero
        set.clear();
        assertEquals("Size after clear()", 0, set.size());
    }
}
