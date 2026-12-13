package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trim_30_SBDUTest {

    @Test
    public void testTrim() {
        // null input should return null
        assertNull("trim(null) should return null", StringUtilities.trim(null));

        // ordinary spaces are removed from both ends
        assertEquals("trim(\"  text  \") should remove surrounding spaces",
                "text", StringUtilities.trim("  text  "));

        // tabs, newlines and carriage returns are also trimmed
        assertEquals("trim(\"\\t\\nline\\r\\n\") should remove control whitespace",
                "line", StringUtilities.trim("\t\nline\r\n"));

        // internal whitespace must be preserved
        assertEquals("trim(\"  a b c  \") should keep internal spaces",
                "a b c", StringUtilities.trim("  a b c  "));

        // a string without leading/trailing whitespace is returned unchanged (same instance)
        String unchanged = "nochange";
        assertSame("trim on a string without trim‑able chars should return the same instance",
                unchanged, StringUtilities.trim(unchanged));

        // a string consisting only of control characters (<= 32) becomes the empty string
        assertEquals("trim of only control chars should be empty string",
                "", StringUtilities.trim("\u0000\u001F "));

        // leading space (character 32) is trimmed, but a character > 32 is not
        assertEquals("trim should remove leading space but keep following '!'", 
                "!A", StringUtilities.trim(" !A"));
        // a string that starts with a non‑trim‑able character remains unchanged
        assertEquals("trim should not affect strings that start with non‑trim‑able chars",
                "!A", StringUtilities.trim("!A"));
    }
}
