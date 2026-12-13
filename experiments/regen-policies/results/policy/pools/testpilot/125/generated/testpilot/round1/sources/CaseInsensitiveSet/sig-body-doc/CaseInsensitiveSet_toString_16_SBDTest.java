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

        // Add elements with varying case
        set.add("Apple");
        set.add("banana");
        set.add("APPLE");   // duplicate (case‑insensitive)
        set.add("BANANA");  // duplicate (case‑insensitive)

        // The toString should reflect insertion order of the first unique keys,
        // preserving the original case of those keys.
        String expected = "[Apple, banana]";
        assertEquals(expected, set.toString());

        // Additional sanity checks: original case is retained and look‑ups are case‑insensitive
        assertTrue(set.contains("Apple"));
        assertTrue(set.contains("banana"));
        assertTrue(set.contains("apple"));   // case‑insensitive lookup
        assertTrue(set.contains("BANANA"));  // case‑insensitive lookup
    }
}
