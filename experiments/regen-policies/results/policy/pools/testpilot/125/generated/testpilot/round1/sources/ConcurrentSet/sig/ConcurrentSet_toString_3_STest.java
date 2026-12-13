package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link ConcurrentSet#toString()} implementation.
 */
public class ConcurrentSet_toString_3_STest {

    @Test
    public void testToString() {
        // Test empty set representation
        ConcurrentSet<String> emptySet = new ConcurrentSet<>();
        assertEquals("[]", emptySet.toString());

        // Test non‑empty set representation
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("alpha");
        set.add("beta");

        String result = set.toString();

        // Basic format checks
        assertTrue("Result should start with '['", result.startsWith("["));
        assertTrue("Result should end with ']'", result.endsWith("]"));

        // Content checks – order is not guaranteed, so we just verify both elements are present
        assertThat(result, Matchers.allOf(
                Matchers.containsString("alpha"),
                Matchers.containsString("beta")
        ));

        // Ensure there are exactly two elements (no duplicates, no extra commas)
        // Remove the surrounding brackets and split on commas
        String inner = result.substring(1, result.length() - 1).trim();
        String[] parts = inner.isEmpty() ? new String[0] : inner.split("\\s*,\\s*");
        assertEquals("There should be exactly two elements in the string representation", 2, parts.length);
    }
}
