package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;

public class StringUtilities_commaSeparatedStringToSet_35_STest {

    @Test
    public void testCommaSeparatedStringToSet() {
        // 1. Normal comma‑separated string with whitespace and duplicate entries
        String input = "  apple , banana,apple , , orange ,  ";
        Set<String> result = StringUtilities.commaSeparatedStringToSet(input);
        // Expected: duplicates removed, whitespace trimmed, empty tokens ignored
        Set<String> expected = new HashSet<>(Arrays.asList("apple", "banana", "orange"));
        assertEquals("Set size should match expected size", expected.size(), result.size());
        assertThat("Set contents should match expected values (order independent)",
                result, Matchers.containsInAnyOrder("apple", "banana", "orange"));

        // 2. Empty string should yield an empty set
        Set<String> emptyResult = StringUtilities.commaSeparatedStringToSet("");
        assertTrue("Empty string should produce an empty set", emptyResult.isEmpty());

        // 3. Null input should also yield an empty set (method is expected to be null‑safe)
        Set<String> nullResult = StringUtilities.commaSeparatedStringToSet(null);
        assertTrue("Null input should produce an empty set", nullResult.isEmpty());
    }
}
