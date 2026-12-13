package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests the {@link ConcurrentSet#toString()} implementation.
 */
public class ConcurrentSet_toString_3_SUTest {

    @Test
    public void testToString() {
        // Empty set should produce "[]"
        ConcurrentSet<Integer> empty = new ConcurrentSet<>();
        assertEquals("[]", empty.toString());

        // Populate a set with a few distinct values
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.add(1);
        set.add(2);
        set.add(3);

        String s = set.toString();

        // The string must start with '[' and end with ']'
        assertTrue("String representation must start with '[' and end with ']'", s.startsWith("[") && s.endsWith("]"));

        // Strip the surrounding brackets and split the remaining content on commas
        String inner = s.substring(1, s.length() - 1).trim();
        String[] parts = inner.isEmpty() ? new String[0] : inner.split("\\s*,\\s*");

        // Convert the split parts back to integers
        Set<Integer> actual = new HashSet<>();
        for (String part : parts) {
            actual.add(Integer.valueOf(part));
        }

        // Verify that all expected elements are present, order is irrelevant
        Set<Integer> expected = new HashSet<>(Arrays.asList(1, 2, 3));
        assertEquals("toString() must contain exactly the added elements", expected, actual);
    }
}
