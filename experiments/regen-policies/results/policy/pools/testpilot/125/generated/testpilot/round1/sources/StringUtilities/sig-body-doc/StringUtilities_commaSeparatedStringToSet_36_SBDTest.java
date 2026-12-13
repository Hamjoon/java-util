package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Set;
import java.util.Arrays;

public class StringUtilities_commaSeparatedStringToSet_36_SBDTest {

    @Test
    public void testCommaSeparatedStringToSet() {
        // Normal case with duplicates, extra spaces and a trailing empty element
        Set<String> normal = StringUtilities.commaSeparatedStringToSet("apple, banana, cherry, apple,  ");
        assertEquals("Expected three distinct trimmed values", 3, normal.size());
        assertTrue("Should contain 'apple'", normal.contains("apple"));
        assertTrue("Should contain 'banana'", normal.contains("banana"));
        assertTrue("Should contain 'cherry'", normal.contains("cherry"));

        // Null input should yield an empty set
        assertTrue("Null input must return empty set",
                StringUtilities.commaSeparatedStringToSet(null).isEmpty());

        // Empty string input
        assertTrue("Empty string must return empty set",
                StringUtilities.commaSeparatedStringToSet("").isEmpty());

        // Whitespace‑only string
        assertTrue("Whitespace‑only string must return empty set",
                StringUtilities.commaSeparatedStringToSet("   ").isEmpty());

        // String consisting only of commas and spaces
        Set<String> onlyCommas = StringUtilities.commaSeparatedStringToSet(" , , , ");
        assertTrue("Only commas/spaces must return empty set", onlyCommas.isEmpty());

        // Verify trimming of each element
        Set<String> trimmed = StringUtilities.commaSeparatedStringToSet("  foo  ,  bar");
        assertThat("Elements must be trimmed and present in any order",
                trimmed, Matchers.containsInAnyOrder("foo", "bar"));
    }
}
