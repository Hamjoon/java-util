package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Set;

public class StringUtilities_commaSeparatedStringToSet_36_SDTest {

    @Test
    public void testCommaSeparatedStringToSet() {
        // Null input should yield an empty set
        assertTrue("Null input should return empty set",
                StringUtilities.commaSeparatedStringToSet(null).isEmpty());

        // Empty string should yield an empty set
        assertTrue("Empty string should return empty set",
                StringUtilities.commaSeparatedStringToSet("").isEmpty());

        // Whitespace‑only string should yield an empty set
        assertTrue("Whitespace‑only string should return empty set",
                StringUtilities.commaSeparatedStringToSet("   ").isEmpty());

        // Normal CSV with spaces, duplicates, and empty entries
        String csv = " apple,banana ,  cherry,apple, ,  ,  date ";
        Set<String> result = StringUtilities.commaSeparatedStringToSet(csv);

        // Verify the set contains the expected trimmed, unique, non‑empty values
        assertThat("Resulting set should contain the expected elements",
                result, Matchers.containsInAnyOrder("apple", "banana", "cherry", "date"));

        // Verify the size matches the number of unique, non‑empty entries
        assertEquals("Set size should be 4 after removing duplicates and empties", 4, result.size());

        // Ensure no empty string slipped through
        assertFalse("Resulting set must not contain empty strings", result.contains(""));
    }
}
