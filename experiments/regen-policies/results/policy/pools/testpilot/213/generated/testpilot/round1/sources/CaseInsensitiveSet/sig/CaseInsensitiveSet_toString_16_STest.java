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
        set.add("apple");   // duplicate, should be ignored because of case‑insensitivity
        set.add("Banana");
        set.add("BANANA");  // duplicate, should be ignored as well

        // Act: obtain the string representation.
        String result = set.toString();

        // Assert: basic collection formatting.
        assertTrue("Result should start with '['", result.startsWith("["));
        assertTrue("Result should end with ']'", result.endsWith("]"));

        // Assert: both distinct elements appear exactly once, preserving the case of the first insertion.
        assertThat("Result should contain the first inserted form of 'Apple'", result, Matchers.containsString("Apple"));
        assertThat("Result should contain the first inserted form of 'Banana'", result, Matchers.containsString("Banana"));

        // Count occurrences of the preserved forms to ensure duplicates are not present.
        int appleCount = result.split("Apple", -1).length - 1;
        int bananaCount = result.split("Banana", -1).length - 1;
        assertEquals("Apple should appear exactly once", 1, appleCount);
        assertEquals("Banana should appear exactly once", 1, bananaCount);

        // Ensure the lower‑case variants do not appear as separate entries.
        assertFalse("Lower‑case 'apple' should not appear as a separate entry", result.contains("apple"));
        assertFalse("Lower‑case 'banana' should not appear as a separate entry", result.contains("banana"));
    }
}
