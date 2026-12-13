package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_toString_16_SDTest {

    @Test
    public void testToString() {
        // Empty set should produce "[]"
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertEquals("[]", set.toString());

        // Add elements with varying case
        set.add("Apple");
        set.add("banana");
        // Adding a duplicate with different case must not create a new entry
        set.add("APPLE");
        set.add("Cherry");

        // The string representation must preserve the original case
        // and reflect the insertion order (duplicates omitted)
        String expected = "[Apple, banana, Cherry]";
        assertEquals(expected, set.toString());

        // Verify that the set still behaves case‑insensitively (not part of toString,
        // but confirms that the duplicate was ignored)
        assertTrue(set.contains("apple"));
        assertTrue(set.contains("BANANA"));
        assertFalse(set.contains("Durian"));
    }
}
