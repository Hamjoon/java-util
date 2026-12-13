package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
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
    public void testToString() {
        // Create a SealableSet and populate it with a known collection of elements.
        SealableSet<Integer> sealable = new SealableSet<>();
        sealable.add(42);
        sealable.add(7);
        sealable.add(19);

        // Verify the string representation contains the expected delimiters.
        String str = sealable.toString();
        assertThat("String should start with '[' and end with ']'", str, Matchers.matchesPattern("^\\[.*\\]$"));

        // Verify that each element appears in the string representation (order is not guaranteed).
        assertThat(str, Matchers.containsString("42"));
        assertThat(str, Matchers.containsString("7"));
        assertThat(str, Matchers.containsString("19"));

        // Seal the set and ensure the string representation is unchanged.
        sealable.seal();
        String sealedStr = sealable.toString();
        assertEquals("String representation must remain the same after sealing", str, sealedStr);

        // As an additional sanity check, compare the parsed elements with the original set.
        // Remove the surrounding brackets and split on commas.
        String inner = sealedStr.substring(1, sealedStr.length() - 1).trim();
        Set<Integer> parsed = new HashSet<>();
        if (!inner.isEmpty()) {
            for (String part : inner.split(",")) {
                parsed.add(Integer.valueOf(part.trim()));
            }
        }
        assertEquals("Parsed elements should match the original set", sealable, parsed);
    }
}
