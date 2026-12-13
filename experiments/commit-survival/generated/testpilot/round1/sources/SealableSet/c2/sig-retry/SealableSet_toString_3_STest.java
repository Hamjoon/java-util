package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests the {@link SealableSet#toString()} implementation.
 */
public class SealableSet_toString_3_STest {

    @Test
    @SuppressWarnings("unchecked")
    public void testToString() {
        // Create a SealableSet and populate it with a known collection of elements.
        // SealableSet is not generic in this version of the library, so we use the raw type.
        SealableSet sealable = new SealableSet();
        sealable.add(42);
        sealable.add(7);
        sealable.add(19);

        // Verify the string representation contains the expected delimiters.
        String str = sealable.toString();
        assertThat("String should start with '[' and end with ']'", str,
                Matchers.matchesPattern("^\\[.*\\]$"));

        // Verify that each element appears in the string representation (order is not guaranteed).
        assertThat(str, Matchers.containsString("42"));
        assertThat(str, Matchers.containsString("7"));
        assertThat(str, Matchers.containsString("19"));

        // As an additional sanity check, compare the parsed elements with the original set.
        // Remove the surrounding brackets and split on commas.
        String inner = str.substring(1, str.length() - 1).trim();
        Set<Integer> parsed = new HashSet<>();
        if (!inner.isEmpty()) {
            for (String part : inner.split(",")) {
                parsed.add(Integer.valueOf(part.trim()));
            }
        }

        // Convert the raw SealableSet to a Set<Integer> for comparison.
        Set<Integer> original = new HashSet<>(sealable);
        assertEquals("Parsed elements should match the original set", original, parsed);
    }
}
