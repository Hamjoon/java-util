package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link CompactSet#toString()} implementation.
 */
public class CompactSet_toString_17_STest {

    @Test
    public void testToString() {
        // Empty set should produce "[]"
        CompactSet<String> empty = new CompactSet<>();
        assertEquals("[]", empty.toString());

        // Populate the set with a few distinct elements
        CompactSet<String> set = new CompactSet<>();
        set.add("apple");
        set.add("banana");
        set.add("cherry");

        // The string representation must start with '[' and end with ']'
        String result = set.toString();
        assertTrue("Result should start with '['", result.startsWith("["));
        assertTrue("Result should end with ']'", result.endsWith("]"));

        // All added elements must appear in the string (order is not guaranteed)
        assertThat(result, Matchers.allOf(
                Matchers.containsString("apple"),
                Matchers.containsString("banana"),
                Matchers.containsString("cherry")
        ));

        // Verify that elements are separated by commas (at least two commas for three elements)
        int commaCount = result.length() - result.replace(",", "").length();
        assertTrue("There should be at least two commas separating three elements", commaCount >= 2);
    }
}
