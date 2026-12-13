package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;

public class StringUtilities_commaSeparatedStringToSet_35_SBTest {

    @Test
    public void testCommaSeparatedStringToSet() {
        // null input should yield an empty set
        Set<String> result = StringUtilities.commaSeparatedStringToSet(null);
        assertTrue("Result should be empty for null input", result.isEmpty());

        // empty string input should yield an empty set
        result = StringUtilities.commaSeparatedStringToSet("");
        assertTrue("Result should be empty for empty string", result.isEmpty());

        // whitespace‑only string should also yield an empty set
        result = StringUtilities.commaSeparatedStringToSet("   ");
        assertTrue("Result should be empty for whitespace‑only string", result.isEmpty());

        // mixed input with spaces, duplicate values and empty entries
        String input = " apple, banana , ,  cherry ,apple,  ,  date ";
        result = StringUtilities.commaSeparatedStringToSet(input);

        // Expected set after trimming, deduplication and removal of empty entries
        Set<String> expected = new HashSet<>(Arrays.asList("apple", "banana", "cherry", "date"));
        assertEquals("Resulting set does not match expected contents", expected, result);

        // Ensure no empty string slipped through
        assertFalse("Result should not contain empty strings", result.contains(""));

        // Verify that duplicates were removed (size should be 4)
        assertEquals("Result set should contain exactly 4 unique elements", 4, result.size());
    }
}
