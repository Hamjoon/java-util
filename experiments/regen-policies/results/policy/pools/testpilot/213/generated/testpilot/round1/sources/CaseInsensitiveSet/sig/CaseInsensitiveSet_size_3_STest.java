package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_size_3_STest {

    @Test
    public void testSize() {
        // Create an empty CaseInsensitiveSet
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();

        // Initially the size should be zero
        assertEquals("Empty set should have size 0", 0, set.size());

        // Add a value – size becomes 1
        set.add("Apple");
        assertEquals("After adding 'Apple' size should be 1", 1, set.size());

        // Adding the same value with different case must not increase the size
        set.add("apple");
        assertEquals("Adding 'apple' (case‑insensitive duplicate) should not change size", 1, set.size());

        // Add a distinct value – size becomes 2
        set.add("Banana");
        assertEquals("After adding distinct 'Banana' size should be 2", 2, set.size());

        // Removing using a different case should remove the element and decrease size
        set.remove("APPLE");
        assertEquals("After removing 'APPLE' size should be 1", 1, set.size());

        // Removing a non‑existent element must leave size unchanged
        set.remove("Cherry");
        assertEquals("Removing non‑existent element should not change size", 1, set.size());
    }
}
