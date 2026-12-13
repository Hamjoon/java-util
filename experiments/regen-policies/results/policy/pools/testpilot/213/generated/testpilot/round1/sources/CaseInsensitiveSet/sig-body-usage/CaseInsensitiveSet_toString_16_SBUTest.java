package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link CaseInsensitiveSet#toString()} implementation.
 */
public class CaseInsensitiveSet_toString_16_SBUTest {

    @Test
    public void testToString() {
        // Arrange: create a case‑insensitive set and add elements with varying case.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("banana");
        set.add("APPLE");   // duplicate, different case
        set.add("Banana");  // duplicate, different case

        // Act: obtain the string representation.
        String result = set.toString();

        // Assert: the set should contain only two distinct elements.
        assertEquals("Set should contain exactly two distinct elements", 2, set.size());

        // The toString() implementation delegates to map.keySet().toString(),
        // which returns the lower‑cased keys (the internal representation).
        // Verify that the string contains the expected lower‑cased values.
        assertThat("Result should contain the lower‑cased 'apple'",
                result, Matchers.containsString("apple"));
        assertThat("Result should contain the lower‑cased 'banana'",
                result, Matchers.containsString("banana"));

        // Verify the overall format looks like a typical Set string representation.
        assertTrue("Result should start with '['", result.startsWith("["));
        assertTrue("Result should end with ']'", result.endsWith("]"));

        // Ensure there are exactly two commas (i.e., two elements) when more than one element is present.
        // For two elements the string will contain exactly one comma.
        long commaCount = result.chars().filter(ch -> ch == ',').count();
        assertEquals("Result should contain exactly one comma for two elements", 1, commaCount);
    }
}
