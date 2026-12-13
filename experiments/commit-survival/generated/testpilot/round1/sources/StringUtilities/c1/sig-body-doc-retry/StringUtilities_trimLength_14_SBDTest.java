package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimLength_14_SBDTest {

    @Test
    public void testTrimLength() {
        // Null input should yield 0
        assertEquals("null input", 0, StringUtilities.trimLength(null));

        // Empty string (no characters) should yield 0
        assertEquals("empty string", 0, StringUtilities.trimLength(""));

        // String with only whitespace should be trimmed to empty, length 0
        assertEquals("whitespace only", 0, StringUtilities.trimLength("   \t\n  "));

        // Normal string without surrounding whitespace
        assertEquals("plain string", 5, StringUtilities.trimLength("Hello"));

        // String with leading and trailing whitespace
        assertEquals("leading/trailing whitespace", 5, StringUtilities.trimLength("  Hello  "));

        // String with internal whitespace should be preserved (after trimming outer whitespace)
        // "  Hello  World  " -> "Hello  World" which has length 12
        assertEquals("internal whitespace", 12, StringUtilities.trimLength("  Hello  World  "));

        // String containing Unicode whitespace characters
        assertEquals("unicode whitespace", 4, StringUtilities.trimLength("\u2003Test\u2003"));
    }
}
