package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code toString()} implementation of {@link SealableSet}.
 */
public class SealableSet_toString_3_STest {

    @Test
    public void testToString() {
        // Empty set should produce the standard empty‑set representation.
        SealableSet<String> empty = new SealableSet<String>();
        assertEquals("[]", empty.toString());

        // Populate a set with a few distinct elements.
        SealableSet<Integer> set = new SealableSet<Integer>();
        set.add(1);
        set.add(2);
        set.add(3);

        String representation = set.toString();

        // The representation must start with '[' and end with ']'.
        assertTrue("String should start with '[' and end with ']'", 
                   representation.startsWith("[") && representation.endsWith("]"));

        // All added elements must appear somewhere in the string.
        assertThat(representation, Matchers.allOf(
                Matchers.containsString("1"),
                Matchers.containsString("2"),
                Matchers.containsString("3")
        ));
    }
}
