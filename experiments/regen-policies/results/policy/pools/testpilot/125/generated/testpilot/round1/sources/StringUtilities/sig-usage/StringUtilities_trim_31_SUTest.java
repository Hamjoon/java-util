package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trim_31_SUTest {

    @Test
    public void testTrim() {
        // null input should return null
        assertNull("trim(null) should return null", StringUtilities.trim(null));

        // empty string should stay empty
        assertEquals("trim(\"\") should return empty string", "", StringUtilities.trim(""));

        // string with only whitespace should become empty string
        assertEquals("trim(\"   \") should return empty string", "", StringUtilities.trim("   "));

        // leading and trailing spaces are removed
        assertEquals("trim(\"  hello world  \") should remove surrounding spaces",
                "hello world", StringUtilities.trim("  hello world  "));

        // internal spaces are preserved
        assertEquals("trim should not affect internal spaces",
                "a b c", StringUtilities.trim("  a b c  "));

        // tabs and newlines are also trimmed
        assertEquals("trim should remove tabs and newlines",
                "line", StringUtilities.trim("\n\tline\r\n"));
    }
}
