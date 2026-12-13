package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CaseInsensitiveSet_toString_16_STest {

    @Test
    public void testToString() {
        // Arrange: create a case‑insensitive set and add elements that differ only by case
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("banana");
        set.add("APPLE"); // duplicate of "Apple" in a different case

        // Act: obtain the string representation
        String result = set.toString();

        // Assert: the representation is a proper collection string
        assertThat("Result should start with '[' and end with ']'", result,
                allOf(startsWith("["), endsWith("]")));

        // The original case of the first inserted element must be preserved
        assertThat("Result should contain the first inserted element with its original case",
                result, containsString("Apple"));

        // The second distinct element must be present
        assertThat("Result should contain the second distinct element",
                result, containsString("banana"));

        // No duplicate (case‑insensitive) entry should appear
        assertFalse("Result must not contain the duplicate element in a different case",
                result.contains("APPLE"));

        // The number of elements reported by toString should match the set size
        // (i.e., two elements: Apple and banana)
        // Strip the surrounding brackets and split on commas to count entries
        String inner = result.substring(1, result.length() - 1).trim();
        String[] parts = inner.isEmpty() ? new String[0] : inner.split("\\s*,\\s*");
        assertEquals("toString should list exactly two distinct elements", 2, parts.length);
    }
}
