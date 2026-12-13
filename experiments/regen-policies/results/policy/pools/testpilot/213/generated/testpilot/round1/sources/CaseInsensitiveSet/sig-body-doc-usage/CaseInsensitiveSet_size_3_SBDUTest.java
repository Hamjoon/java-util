package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_size_3_SBDUTest {

    @Test
    public void testSize() {
        // Create an empty CaseInsensitiveSet
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();

        // Empty set should have size 0
        assertEquals("Initial size should be 0", 0, set.size());

        // Add a string in mixed case
        set.add("Hello");
        assertEquals("Size should be 1 after adding 'Hello'", 1, set.size());

        // Adding the same string with different case must not increase size
        set.add("hello");
        assertEquals("Size should remain 1 after adding case‑insensitive duplicate 'hello'", 1, set.size());

        // Add a different string
        set.add("World");
        assertEquals("Size should be 2 after adding distinct element 'World'", 2, set.size());

        // Removing using a different case should affect the set
        set.remove("HELLO");
        assertEquals("Size should be 1 after removing 'HELLO'", 1, set.size());

        // Ensure the remaining element is still present
        assertTrue("Set should still contain 'World'", set.contains("world"));
    }
}
