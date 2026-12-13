package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link CompactSet#toString()}.
 */
public class CompactSet_toString_16_STest {

    @Test
    public void testToString() {
        // Empty set should produce "[]"
        CompactSet<String> empty = new CompactSet<>();
        assertEquals("[]", empty.toString());

        // Populate a set with two distinct elements
        CompactSet<String> set = new CompactSet<>();
        set.add("apple");
        set.add("banana");

        String result = set.toString();

        // The string representation must be bracketed
        assertTrue("Result should start with '['", result.startsWith("["));
        assertTrue("Result should end with ']'", result.endsWith("]"));

        // Both elements must appear somewhere inside the brackets
        assertThat(result, Matchers.allOf(
                Matchers.containsString("apple"),
                Matchers.containsString("banana")
        ));

        // When more than one element is present, a comma separator should be used
        assertTrue("Result should contain a comma separating elements", result.contains(","));
    }
}
