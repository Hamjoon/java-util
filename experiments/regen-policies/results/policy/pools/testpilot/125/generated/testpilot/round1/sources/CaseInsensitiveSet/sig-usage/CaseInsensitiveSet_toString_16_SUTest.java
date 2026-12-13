package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_toString_16_SUTest {

    @Test
    public void testToString() {
        // Empty set should produce "[]"
        CaseInsensitiveSet empty = new CaseInsensitiveSet();
        assertEquals("[]", empty.toString());

        // Populate the set with case‑variant strings
        CaseInsensitiveSet set = new CaseInsensitiveSet();
        set.add("Apple");
        set.add("banana");
        // This is a case‑insensitive duplicate of "Apple"
        set.add("APPLE");

        // Verify the logical size (duplicate must be ignored)
        assertEquals(2, set.size());

        // Verify that the set reports containment case‑insensitively
        assertTrue(set.contains("apple"));
        assertTrue(set.contains("BANANA"));

        // The toString() should reflect the insertion order of the first
        // distinct values and must not contain the duplicate entry.
        String result = set.toString();
        assertEquals("[Apple, banana]", result);
        assertFalse(result.contains("APPLE"));
    }
}
