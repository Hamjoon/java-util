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
        // Empty set should produce "[{}]" (the current implementation uses this format)
        ConcurrentSet<String> empty = new ConcurrentSet<>();
        assertEquals("[{}]", empty.toString());

        // Populate the set with a few distinct elements
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        String result = set.toString();

        // The string representation must start with '[' and end with ']'
        assertTrue("Result should start with '['", result.startsWith("["));
        assertTrue("Result should end with ']'", result.endsWith("]"));

        // All added elements must appear somewhere in the string (order is not guaranteed)
        assertThat(result, Matchers.allOf(
                Matchers.containsString("alpha"),
                Matchers.containsString("beta"),
                Matchers.containsString("gamma")
        ));

        // Adding a duplicate element must not change the string representation
        set.add("alpha"); // duplicate
        String afterDuplicate = set.toString();
        assertEquals("String representation should be unchanged after adding a duplicate",
                result, afterDuplicate);
    }
}
