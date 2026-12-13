package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trim_31_SBUTest {

    @Test
    public void testTrim() {
        // Null input should return null
        assertNull("trim(null) should return null", StringUtilities.trim(null));

        // Strings with leading and trailing spaces should be trimmed
        assertEquals("text", StringUtilities.trim("  text  "));
        assertEquals("text", StringUtilities.trim("\ttext\n"));
        assertEquals("text", StringUtilities.trim("\n\t text \t\n"));

        // Strings without surrounding whitespace should be unchanged
        assertEquals("alreadyTrimmed", StringUtilities.trim("alreadyTrimmed"));

        // Empty string should stay empty
        assertEquals("", StringUtilities.trim(""));

        // String consisting only of whitespace should become empty string
        assertEquals("", StringUtilities.trim("   "));
        assertEquals("", StringUtilities.trim("\t\n\r"));
    }
}
