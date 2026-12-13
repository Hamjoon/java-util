package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_size_3_STest {

    @Test
    public void testSize() {
        // Create an empty CaseInsensitiveSet
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();

        // Verify initial size is zero
        assertEquals("Initial size should be 0", 0, set.size());

        // Add a first element and verify size increments
        set.add("Hello");
        assertEquals("Size should be 1 after adding 'Hello'", 1, set.size());

        // Adding the same word with different case must not increase size
        set.add("HELLO");
        assertEquals("Size should remain 1 after adding case‑insensitive duplicate 'HELLO'", 1, set.size());

        // Add a distinct element
        set.add("World");
        assertEquals("Size should be 2 after adding distinct element 'World'", 2, set.size());

        // Removing an element (case‑insensitively) should decrement size
        set.remove("hello");
        assertEquals("Size should be 1 after removing 'hello'", 1, set.size());

        // Removing a non‑existent element must not change size
        set.remove("nonexistent");
        assertEquals("Size should remain 1 after attempting to remove a non‑existent element", 1, set.size());

        // Clear the set and verify size returns to zero
        set.clear();
        assertEquals("Size should be 0 after clearing the set", 0, set.size());
    }
}
