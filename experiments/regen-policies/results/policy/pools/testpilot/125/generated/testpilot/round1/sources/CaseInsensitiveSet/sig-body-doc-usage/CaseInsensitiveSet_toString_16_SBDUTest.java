package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_toString_16_SBDUTest {

    @Test
    public void testToString() {
        // Empty set should produce "[]"
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertEquals("[]", set.toString());

        // Add elements with varying case
        set.add("Apple");
        set.add("banana");
        set.add("APPLE");   // duplicate (case‑insensitive) – should be ignored
        set.add("Cherry");

        // Expected order is the insertion order of the first occurrence of each case‑insensitive key
        String expected = "[Apple, banana, Cherry]";
        assertEquals(expected, set.toString());

        // Verify that the original case of the first inserted element is preserved
        assertTrue(set.toString().contains("Apple"));
        assertTrue(set.toString().contains("banana"));
        assertTrue(set.toString().contains("Cherry"));
        // The duplicate "APPLE" must not appear
        assertFalse(set.toString().contains("APPLE"));
    }
}
