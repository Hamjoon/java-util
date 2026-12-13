package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_count_18_SUTest {

    @Test
    public void testCount() {
        // Basic counting
        assertEquals(0, StringUtilities.count("", 'a'));
        assertEquals(0, StringUtilities.count("hello", 'z'));

        // Single occurrence
        assertEquals(1, StringUtilities.count("apple", 'a'));
        assertEquals(1, StringUtilities.count("banana", 'b'));

        // Multiple occurrences
        assertEquals(3, StringUtilities.count("abracadabra", 'a'));
        assertEquals(2, StringUtilities.count("Mississippi", 's'));

        // Characters at the edges
        assertEquals(1, StringUtilities.count("x", 'x'));
        assertEquals(2, StringUtilities.count("xyx", 'x'));

        // Repeated same character
        assertEquals(5, StringUtilities.count("aaaaa", 'a'));

        // Unicode characters (BMP only – char literals must be a single UTF‑16 code unit)
        assertEquals(2, StringUtilities.count("café naïve café", 'é'));

        // Null input – expected to return 0 (defensive behavior)
        assertEquals(0, StringUtilities.count(null, 'a'));
    }
}
