package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_size_3_SBTest {

    @Test
    public void testSize() {
        // Create an empty CaseInsensitiveSet
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();

        // Initially the size should be 0
        assertEquals("Empty set should have size 0", 0, set.size());

        // Add a first element
        set.add("Hello");
        assertEquals("After adding one element size should be 1", 1, set.size());

        // Add a second, distinct element
        set.add("world");
        assertEquals("After adding a second distinct element size should be 2", 2, set.size());

        // Add a duplicate element with different case – should NOT increase size
        set.add("HELLO");
        assertEquals("Adding a case‑insensitive duplicate should not change size", 2, set.size());

        // Remove an element (case‑insensitively) and verify size decreases
        set.remove("World");
        assertEquals("After removing an element size should be 1", 1, set.size());

        // Remove the remaining element and verify size returns to 0
        set.remove("hello");
        assertEquals("After removing all elements size should be 0", 0, set.size());
    }
}
