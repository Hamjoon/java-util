package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trim_31_SBDUTest {

    @Test
    public void testTrim() {
        // null input should stay null
        assertNull("trim(null) should return null", StringUtilities.trim(null));

        // ordinary leading/trailing spaces are removed
        assertEquals("text", StringUtilities.trim("  text  "));

        // string without trim‑able characters is returned unchanged
        assertEquals("alreadyTrimmed", StringUtilities.trim("alreadyTrimmed"));

        // a string consisting only of whitespace becomes an empty string
        assertEquals("", StringUtilities.trim("   \t\n\r"));

        // control characters (code point <= 32) at the ends are trimmed
        String control = "\u0001\u001FHello World\u001F\u0002";
        assertEquals("Hello World", StringUtilities.trim(control));

        // mixture of whitespace and control characters
        String mixed = "\u0000  \tHello\u0003  ";
        assertEquals("Hello", StringUtilities.trim(mixed));
    }
}
