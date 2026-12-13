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

        // Add a value and verify size increments
        set.add("Hello");
        assertEquals("Set should have size 1 after adding one element", 1, set.size());

        // Adding the same value with different case must not increase size
        set.add("hello");
        assertEquals("Case‑insensitive duplicate should not change size", 1, set.size());

        // Add a distinct value
        set.add("World");
        assertEquals("Set should have size 2 after adding a second distinct element", 2, set.size());

        // Removing an element (case‑insensitively) should decrement size
        set.remove("HELLO");
        assertEquals("Size should be 1 after removing an element", 1, set.size());

        // Clear the set and verify size returns to 0
        set.clear();
        assertEquals("Size should be 0 after clearing the set", 0, set.size());
    }
}
