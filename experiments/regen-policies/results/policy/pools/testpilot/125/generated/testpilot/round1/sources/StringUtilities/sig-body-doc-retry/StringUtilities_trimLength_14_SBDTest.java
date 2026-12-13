package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimLength_14_SBDTest {

    @Test
    public void testTrimLength() {
        // Null input should yield 0
        assertEquals("Null input should return 0", 0, StringUtilities.trimLength(null));

        // Empty string (already trimmed) should yield 0
        assertEquals("Empty string should return 0", 0, StringUtilities.trimLength(""));

        // String with only whitespace should be trimmed to empty
        assertEquals("Whitespace-only string should return 0", 0, StringUtilities.trimLength("   \t\n  "));

        // Normal string without surrounding whitespace
        assertEquals("Untrimmed string length should match its length", 5, StringUtilities.trimLength("Hello"));

        // String with leading and trailing whitespace
        assertEquals("String with surrounding whitespace should be trimmed before length is measured",
                5, StringUtilities.trimLength("  Hello  "));

        // String with internal whitespace should keep internal spaces
        // After trimming leading/trailing spaces, "Hello  World" has length 12 (5 + 2 + 5)
        assertEquals("Internal spaces are not trimmed", 12, StringUtilities.trimLength("  Hello  World  "));
    }
}
