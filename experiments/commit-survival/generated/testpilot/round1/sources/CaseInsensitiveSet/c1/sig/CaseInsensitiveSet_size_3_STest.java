package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_size_3_STest {

    @Test
    public void testSize() {
        // Create an empty CaseInsensitiveSet
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();

        // Initially the size should be 0
        assertEquals("Empty set should have size 0", 0, set.size());

        // Add a string and verify size increments
        set.add("Hello");
        assertEquals("Set should have size 1 after adding 'Hello'", 1, set.size());

        // Adding the same string with different case must not increase size
        set.add("hello");
        assertEquals("Case‑insensitive duplicate should not change size", 1, set.size());

        // Add another distinct string
        set.add("World");
        assertEquals("Set should have size 2 after adding 'World'", 2, set.size());

        // Remove an element using a different case
        set.remove("HELLO");
        assertEquals("Removing 'HELLO' should reduce size to 1", 1, set.size());

        // Clear the set and verify size returns to 0
        set.clear();
        assertEquals("After clear, size should be 0", 0, set.size());
    }
}
