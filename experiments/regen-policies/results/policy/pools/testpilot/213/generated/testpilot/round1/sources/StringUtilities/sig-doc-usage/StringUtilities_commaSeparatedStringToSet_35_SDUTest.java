package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;

public class StringUtilities_commaSeparatedStringToSet_35_SDUTest {

    @Test
    public void testCommaSeparatedStringToSet() {
        // null input should yield an empty set
        Set<String> nullResult = StringUtilities.commaSeparatedStringToSet(null);
        assertTrue("Result for null input should be empty", nullResult.isEmpty());

        // empty string input should yield an empty set
        Set<String> emptyResult = StringUtilities.commaSeparatedStringToSet("");
        assertTrue("Result for empty string should be empty", emptyResult.isEmpty());

        // whitespace‑only string should also yield an empty set
        Set<String> whitespaceResult = StringUtilities.commaSeparatedStringToSet("   ");
        assertTrue("Result for whitespace‑only string should be empty", whitespaceResult.isEmpty());

        // typical CSV with spaces, empty entries and duplicates
        String csv = "apple, banana , , cherry,apple,  ";
        Set<String> expected = new HashSet<>(Arrays.asList("apple", "banana", "cherry"));
        Set<String> actual = StringUtilities.commaSeparatedStringToSet(csv);

        // verify the content matches expected unique, trimmed values
        assertEquals("Set content does not match expected values", expected, actual);
        // ensure no null elements are present
        assertFalse("Result set should not contain null", actual.contains(null));
        // verify the size reflects only the unique, non‑empty entries
        assertEquals("Result set size is incorrect", 3, actual.size());
    }
}
