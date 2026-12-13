package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.ConcurrentNullSafeMap;   // corrected import
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashSet;
import java.util.Set;

/**
 * Tests the {@code toString()} implementation of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_toString_27_SDTest {

    @Test
    public void testToString() {
        // Create an empty map and verify its string representation.
        AbstractConcurrentNullSafeMap<String, Integer> map = new ConcurrentNullSafeMap<>();
        assertEquals("{}", map.toString());

        // Add a single entry and verify the exact format.
        map.put("foo", 42);
        assertEquals("{foo=42}", map.toString());

        // Add a second entry. The order of entries is not guaranteed for a hash‑based map,
        // so we verify the overall structure and the presence of both mappings.
        map.put("bar", 7);
        String result = map.toString();

        // Basic structural checks.
        assertTrue("Result should start with '{'", result.startsWith("{"));
        assertTrue("Result should end with '}'", result.endsWith("}"));

        // Strip the surrounding braces and split the remaining string.
        String inner = result.substring(1, result.length() - 1);
        String[] parts = inner.split(", ");

        // There must be exactly two key‑value pairs.
        assertEquals("There should be two entries", 2, parts.length);

        // Verify that both expected mappings are present, regardless of order.
        Set<String> entries = new HashSet<>();
        for (String part : parts) {
            entries.add(part);
        }
        assertTrue("Missing entry foo=42", entries.contains("foo=42"));
        assertTrue("Missing entry bar=7", entries.contains("bar=7"));
    }
}
