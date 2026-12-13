package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_toString_16_SDUTest {

    @Test
    public void testToString() {
        // Empty set should produce "[]"
        CaseInsensitiveSet<String> empty = new CaseInsensitiveSet<>();
        assertEquals("[]", empty.toString());

        // Add elements with distinct case‑insensitive keys
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("banana");
        set.add("Cherry");
        // Verify normal order and original case preservation
        assertEquals("[Apple, banana, Cherry]", set.toString());

        // Adding a duplicate with different case must not change the set
        set.add("APPLE");   // duplicate of "Apple"
        set.add("BANANA");  // duplicate of "banana"
        // The string representation must stay the same (original case kept, order unchanged)
        assertEquals("[Apple, banana, Cherry]", set.toString());

        // Verify iteration order matches insertion order of the first occurrence
        // Add a new element after duplicates to ensure it appears at the end
        set.add("date");
        assertEquals("[Apple, banana, Cherry, date]", set.toString());

        // Finally, ensure that the toString output contains the exact elements
        // and no extra whitespace or characters.
        String result = set.toString();
        assertTrue(result.startsWith("[") && result.endsWith("]"));
        assertTrue(result.contains("Apple"));
        assertTrue(result.contains("banana"));
        assertTrue(result.contains("Cherry"));
        assertTrue(result.contains("date"));
    }
}
