package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashSet;
import java.util.Set;

/**
 * Tests the {@link CaseInsensitiveSet#toString()} implementation.
 */
public class CaseInsensitiveSet_toString_16_SUTest {

    @Test
    public void testToString() {
        // Arrange: create a case‑insensitive set and add elements with varying case.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("banana");
        // Adding a duplicate element with different case should not increase the size.
        set.add("APPLE");

        // Act: obtain the string representation.
        String result = set.toString();

        // Assert: the string must start with '[' and end with ']'.
        assertTrue("Result should start with '['", result.startsWith("["));
        assertTrue("Result should end with ']'", result.endsWith("]"));

        // Strip the surrounding brackets and split the remaining content.
        String inner = result.substring(1, result.length() - 1).trim();
        // If the set is empty, inner will be empty; otherwise split on commas.
        Set<String> actualElements = new HashSet<>();
        if (!inner.isEmpty()) {
            for (String token : inner.split(",")) {
                actualElements.add(token.trim());
            }
        }

        // Expected elements: the first case of each distinct value should be retained.
        Set<String> expectedElements = new HashSet<>();
        expectedElements.add("Apple");
        expectedElements.add("banana");

        assertEquals("The toString() representation should contain exactly the expected elements",
                expectedElements, actualElements);
    }
}
