package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link CaseInsensitiveSet#toString()} implementation.
 */
public class CaseInsensitiveSet_toString_16_STest {

    @Test
    public void testToString() {
        // Arrange: create a case‑insensitive set and add values that differ only by case.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("banana");
        set.add("APPLE"); // duplicate, should be ignored because of case‑insensitivity

        // Act: obtain the string representation.
        String result = set.toString();

        // Assert: the set should contain only two distinct elements.
        assertEquals("Set should contain exactly two distinct elements", 2, set.size());

        // The string representation must include the original values that were first added.
        assertThat("String representation should contain the first 'Apple' entry",
                result, Matchers.containsString("Apple"));
        assertThat("String representation should contain the 'banana' entry",
                result, Matchers.containsString("banana"));

        // The duplicate entry (different case) must not appear.
        assertFalse("String representation must not contain the duplicate 'APPLE' entry",
                result.contains("APPLE"));

        // The format should resemble the default Set toString: starts with '[' and ends with ']'.
        assertTrue("String representation should start with '['", result.startsWith("["));
        assertTrue("String representation should end with ']'", result.endsWith("]"));
    }
}
