package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_size_3_SDUTest {

    @Test
    public void testSize() {
        // Create an empty set and verify initial size
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertEquals("Initial size should be 0", 0, set.size());

        // Add a first element and verify size increments
        set.add("Hello");
        assertEquals("Size should be 1 after adding 'Hello'", 1, set.size());

        // Add a distinct element (different word) and verify size increments
        set.add("world");
        assertEquals("Size should be 2 after adding 'world'", 2, set.size());

        // Add a case‑variant of an existing element and verify size does NOT change
        set.add("HELLO");
        assertEquals("Size should remain 2 after adding case‑variant 'HELLO'", 2, set.size());

        // Add another case‑variant of the second element
        set.add("World");
        assertEquals("Size should remain 2 after adding case‑variant 'World'", 2, set.size());

        // Clear the set and verify size resets to 0
        set.clear();
        assertEquals("Size should be 0 after clear()", 0, set.size());
    }
}
