package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_toString_16_SBDTest {

    @Test
    public void testToString() {
        // Verify empty set representation
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertEquals("[]", set.toString());

        // Add elements with distinct original case
        set.add("Apple");
        set.add("banana");
        set.add("Cherry");

        // Add duplicates using different case – they must not affect the set
        set.add("apple");
        set.add("BANANA");
        set.add("cherry");

        // The string representation must preserve the original case and insertion order
        String expected = "[Apple, banana, Cherry]";
        assertEquals(expected, set.toString());

        // Additional sanity checks
        assertEquals(3, set.size());               // duplicates ignored
        assertTrue(set.contains("APPLE"));         // case‑insensitive contains
        assertTrue(set.contains("BaNaNa"));
    }
}
