package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_trim_31_SDTest {

    @Test
    public void testTrim() {
        // null input should return null
        assertNull("trim(null) should return null", StringUtilities.trim(null));

        // empty string stays empty
        assertEquals("trim(\"\") should return empty string", "", StringUtilities.trim(""));

        // string with only whitespace characters should become empty
        assertEquals("trim(\"   \\t\\n\\r  \") should return empty string",
                "", StringUtilities.trim("   \t\n\r  "));

        // leading and trailing spaces are removed, internal spaces stay intact
        String withSpaces = "   hello   world   ";
        assertEquals("trim should remove outer spaces only",
                "hello   world", StringUtilities.trim(withSpaces));

        // control characters (<= 32) at the ends are removed
        String withControls = "\u0001\u0002foo bar\u001F\u001E";
        assertEquals("trim should remove control characters at both ends",
                "foo bar", StringUtilities.trim(withControls));

        // combination of spaces and control characters
        String mixed = " \t\u0003  mixed content \u001F \n ";
        assertEquals("trim should handle mixed whitespace and control chars",
                "mixed content", StringUtilities.trim(mixed));

        // string with no trim‑able characters should be returned unchanged
        String unchanged = "noTrimNeeded";
        assertSame("trim should return the same instance when no trimming is needed",
                unchanged, StringUtilities.trim(unchanged));
    }
}
