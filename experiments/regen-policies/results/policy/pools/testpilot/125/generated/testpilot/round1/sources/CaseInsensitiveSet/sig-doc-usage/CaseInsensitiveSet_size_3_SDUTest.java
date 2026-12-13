package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_size_3_SDUTest {

    @Test
    public void testSize() {
        // Empty set should have size 0
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertEquals("Empty set should have size 0", 0, set.size());

        // Add a single element
        set.add("Hello");
        assertEquals("After adding one element size should be 1", 1, set.size());

        // Add a different element
        set.add("world");
        assertEquals("After adding a second distinct element size should be 2", 2, set.size());

        // Adding the same word with different case must NOT increase size
        set.add("HELLO");
        assertEquals("Adding a case‑insensitive duplicate must not change size", 2, set.size());

        set.add("World");
        assertEquals("Adding another case‑insensitive duplicate must not change size", 2, set.size());

        // Add a third distinct element
        set.add("Another");
        assertEquals("After adding a third distinct element size should be 3", 3, set.size());

        // Removing using a different case must decrease size
        set.remove("hello");
        assertEquals("Removing a case‑insensitive element must decrease size", 2, set.size());

        // Removing a non‑existent element must leave size unchanged
        set.remove("nonexistent");
        assertEquals("Removing a non‑existent element must not change size", 2, set.size());

        // Clear the set and verify size is zero again
        set.clear();
        assertEquals("After clear size should be 0", 0, set.size());
    }
}
