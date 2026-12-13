package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;

public class StringUtilities_commaSeparatedStringToSet_35_SBDTest {

    @Test
    public void testCommaSeparatedStringToSet() {
        // Null input should yield an empty set
        Set<String> nullResult = StringUtilities.commaSeparatedStringToSet(null);
        assertTrue("Result for null input should be empty", nullResult.isEmpty());

        // Empty string input should yield an empty set
        Set<String> emptyResult = StringUtilities.commaSeparatedStringToSet("");
        assertTrue("Result for empty string should be empty", emptyResult.isEmpty());

        // Whitespace‑only string should yield an empty set
        Set<String> wsResult = StringUtilities.commaSeparatedStringToSet("   \t\n");
        assertTrue("Result for whitespace‑only string should be empty", wsResult.isEmpty());

        // Normal CSV with spaces, duplicates and trailing commas
        Set<String> fruitResult = StringUtilities.commaSeparatedStringToSet("apple, banana, cherry, apple,  ");
        Set<String> expectedFruits = new HashSet<>(Arrays.asList("apple", "banana", "cherry"));
        assertEquals("Should contain unique trimmed fruit names", expectedFruits, fruitResult);

        // CSV containing empty entries and extra whitespace
        Set<String> mixedResult = StringUtilities.commaSeparatedStringToSet(" , ,foo, ,bar,");
        assertThat("Should contain only non‑empty trimmed tokens",
                mixedResult, Matchers.containsInAnyOrder("foo", "bar"));
    }
}
