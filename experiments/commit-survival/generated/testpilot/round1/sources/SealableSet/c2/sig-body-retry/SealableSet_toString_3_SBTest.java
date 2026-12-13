package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code toString()} implementation of {@link SealableSet}.
 */
public class SealableSet_toString_3_SBTest {

    @Test
    public void testToString() {
        // Create a SealableSet and populate it with a few distinct values.
        SealableSet<Integer> set = new SealableSet<Integer>();
        set.add(10);
        set.add(20);
        set.add(30);

        // Capture the string representation.
        String result = set.toString();

        // The representation should contain all added elements.
        assertThat(result, Matchers.allOf(
                Matchers.containsString("10"),
                Matchers.containsString("20"),
                Matchers.containsString("30")
        ));

        // It should also look like a typical Set string: starts with '[' and ends with ']'.
        assertTrue("Result should start with '['", result.startsWith("["));
        assertTrue("Result should end with ']'", result.endsWith("]"));
    }
}
