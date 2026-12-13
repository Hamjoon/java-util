package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_count_18_SUTest {

    @Test
    public void testCount() {
        // Empty string should yield 0 occurrences
        assertEquals("Empty string", 0, StringUtilities.count("", 'a'));

        // No matching character
        assertEquals("No match", 0, StringUtilities.count("hello world", 'z'));

        // Single occurrence
        assertEquals("Single occurrence", 1, StringUtilities.count("a", 'a'));

        // Multiple occurrences, case‑sensitive
        assertEquals("Multiple occurrences (banana)", 3, StringUtilities.count("banana", 'a'));

        // Overlapping characters
        assertEquals("Overlapping characters (Mississippi)", 4, StringUtilities.count("Mississippi", 's'));

        // Count whitespace characters
        assertEquals("Whitespace count", 2, StringUtilities.count("a b c d", ' '));

        // Count special characters
        assertEquals("Special character count", 2, StringUtilities.count("line1\nline2\n", '\n'));
    }
}
