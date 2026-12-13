package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link ConcurrentSet#toString()}.
 */
public class ConcurrentSet_toString_3_STest {

    @Test
    public void testToString() {
        // Test empty set representation – ConcurrentSet currently formats an empty set as "[{}]"
        ConcurrentSet<String> emptySet = new ConcurrentSet<>();
        assertEquals("[{}]", emptySet.toString());

        // Test non‑empty set representation
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("apple");
        set.add("banana");
        set.add("cherry");

        String result = set.toString();

        // Basic format checks
        assertTrue("String should start with '['", result.startsWith("["));
        assertTrue("String should end with ']'", result.endsWith("]"));

        // Extract the inner representation (may be wrapped in braces)
        String inner = result.substring(1, result.length() - 1).trim();

        // Remove surrounding braces if present (e.g., "[{apple, banana, cherry}]")
        if (inner.startsWith("{") && inner.endsWith("}")) {
            inner = inner.substring(1, inner.length() - 1).trim();
        }

        // Handle possible empty inner string (should not happen here)
        assertFalse("Inner representation should not be empty for a non‑empty set", inner.isEmpty());

        String[] parts = inner.split("\\s*,\\s*");
        Set<String> actualElements = new HashSet<>(Arrays.asList(parts));

        Set<String> expectedElements = new HashSet<>(Arrays.asList("apple", "banana", "cherry"));
        assertEquals("All added elements must appear in the toString output", expectedElements, actualElements);
    }
}
