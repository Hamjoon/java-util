package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;

public class StringUtilities_commaSeparatedStringToSet_36_SBTest {

    @Test
    public void testCommaSeparatedStringToSet() {
        // 1. Null input should yield an empty set
        Set<String> result = StringUtilities.commaSeparatedStringToSet(null);
        assertTrue("Result should be empty for null input", result.isEmpty());

        // 2. Empty string should yield an empty set
        result = StringUtilities.commaSeparatedStringToSet("");
        assertTrue("Result should be empty for empty string", result.isEmpty());

        // 3. Whitespace‑only string should yield an empty set
        result = StringUtilities.commaSeparatedStringToSet("   \t\n");
        assertTrue("Result should be empty for whitespace‑only string", result.isEmpty());

        // 4. Normal case with spaces, empty entries and duplicates
        result = StringUtilities.commaSeparatedStringToSet("apple, banana , , orange,apple");
        Set<String> expected = new HashSet<>(Arrays.asList("apple", "banana", "orange"));
        assertEquals("Result should contain trimmed, unique values", expected, result);

        // 5. Verify that leading/trailing whitespace is trimmed
        result = StringUtilities.commaSeparatedStringToSet("  foo  ,bar");
        assertThat("Result should contain trimmed values regardless of surrounding spaces",
                result, Matchers.containsInAnyOrder("foo", "bar"));
    }
}
