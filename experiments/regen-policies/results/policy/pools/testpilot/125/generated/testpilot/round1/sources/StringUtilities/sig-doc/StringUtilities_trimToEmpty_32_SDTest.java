package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimToEmpty_32_SDTest {

    @Test
    public void testTrimToEmpty() {
        // Null input should return an empty string
        assertEquals("null input should yield empty string", "", StringUtilities.trimToEmpty(null));

        // Empty string should stay empty
        assertEquals("empty string should stay empty", "", StringUtilities.trimToEmpty(""));

        // String with only whitespace should become empty after trim
        assertEquals("whitespace only should become empty", "", StringUtilities.trimToEmpty("   "));
        assertEquals("tab and newline only should become empty", "", StringUtilities.trimToEmpty("\t\n\r"));

        // Normal strings should be trimmed
        assertEquals("leading and trailing spaces should be trimmed",
                "abc", StringUtilities.trimToEmpty("  abc  "));
        assertEquals("mixed whitespace should be trimmed",
                "abc", StringUtilities.trimToEmpty("\t\nabc\r\n"));
    }
}
