package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests the {@link CompactSet#toString()} implementation.
 */
public class CompactSet_toString_17_SUTest {

    @Test
    public void testToString() {
        // ----- empty set -------------------------------------------------
        CompactSet<String> empty = new CompactSet<>();
        assertEquals("[]", empty.toString());

        // ----- non‑empty set ---------------------------------------------
        CompactSet<String> set = new CompactSet<>();
        set.add("apple");
        set.add("banana");
        set.add("cherry");

        String result = set.toString();

        // Verify the format: starts with '[' and ends with ']'
        assertTrue("Result should start with '['", result.startsWith("["));
        assertTrue("Result should end with ']'", result.endsWith("]"));

        // Strip the surrounding brackets and split the remaining text
        String inner = result.substring(1, result.length() - 1).trim();
        assertFalse("Inner representation should not be empty for a non‑empty set", inner.isEmpty());

        // Split on commas (allow optional whitespace) and collect into a Set
        String[] parts = inner.split(",\\s*");
        Set<String> parsed = new HashSet<>(Arrays.asList(parts));

        // The parsed elements must match the original set's elements (order is not guaranteed)
        assertEquals("Parsed elements must equal the set's elements", set, parsed);
    }
}
