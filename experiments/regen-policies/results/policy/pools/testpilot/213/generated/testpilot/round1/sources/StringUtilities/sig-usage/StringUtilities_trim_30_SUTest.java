package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trim_30_SUTest {

    @Test
    public void testTrim() {
        // Normal case: leading and trailing spaces are removed
        assertEquals("text", StringUtilities.trim("  text  "));

        // No spaces: string should be returned unchanged
        assertEquals("alreadyTrimmed", StringUtilities.trim("alreadyTrimmed"));

        // Mixed whitespace characters (tabs, newlines, etc.) are trimmed
        assertEquals("mixed", StringUtilities.trim("\t\n mixed \r\n"));

        // Empty string stays empty
        assertEquals("", StringUtilities.trim(""));

        // String consisting only of whitespace becomes empty string
        assertEquals("", StringUtilities.trim("   \t\n  "));

        // Null input should return null (as per typical utility contract)
        assertNull(StringUtilities.trim(null));
    }
}
