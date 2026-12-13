package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trim_30_SDUTest {

    @Test
    public void testTrim() {
        // null input should return null
        assertNull("trim(null) should return null", StringUtilities.trim(null));

        // empty string stays empty
        assertEquals("trim(\"\") should return empty string", "", StringUtilities.trim(""));

        // string with only whitespace characters should become empty
        assertEquals("trim(\"   \\t\\n  \") should return empty string",
                "", StringUtilities.trim("   \t\n  "));

        // leading and trailing spaces are removed, internal spaces stay intact
        assertEquals("trim(\"  hello world  \") should return \"hello world\"",
                "hello world", StringUtilities.trim("  hello world  "));

        // control characters (<= 32) are trimmed from both ends
        String control = "\u0001\u0002\u001Ftest\u001F\u0002\u0001";
        assertEquals("trim control characters", "test", StringUtilities.trim(control));

        // characters just above the trim threshold (e.g., space is 32, '!' is 33) are not removed
        assertEquals("trim should not remove characters > 32",
                "!test!", StringUtilities.trim("!test!"));
        assertEquals("trim should not remove characters > 32 with surrounding spaces",
                "!test!", StringUtilities.trim("  !test!  "));
    }
}
