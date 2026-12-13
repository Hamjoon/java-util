package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_toString_16_SBDUTest {

    @Test
    public void testToString() {
        // Create a case‑insensitive set and add elements with varying case.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertEquals("[]", set.toString()); // empty set

        set.add("Apple");
        set.add("banana");
        // Adding a duplicate element with different case should not create a new entry.
        set.add("APPLE");
        set.add("BANANA");

        // The toString() implementation should preserve the original case of the first
        // inserted value for each case‑insensitive key and reflect the iteration order.
        String expected = "[Apple, banana]";
        assertEquals(expected, set.toString());

        // Verify that the set really contains only the two distinct case‑insensitive values.
        assertTrue(set.contains("apple"));
        assertTrue(set.contains("BANANA"));
        assertEquals(2, set.size());
    }
}
