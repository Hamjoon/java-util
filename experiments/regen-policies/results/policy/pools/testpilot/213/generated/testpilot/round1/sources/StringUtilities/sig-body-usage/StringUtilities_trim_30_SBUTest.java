package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trim_30_SBUTest {

    @Test
    public void testTrim() {
        // null input should return null
        assertNull(StringUtilities.trim(null));

        // leading and trailing spaces are removed
        assertEquals("text", StringUtilities.trim("  text  "));

        // string without surrounding whitespace is unchanged
        assertEquals("text", StringUtilities.trim("text"));

        // tabs, newlines and carriage returns are also trimmed
        assertEquals("abc", StringUtilities.trim("\t\n abc \r\n"));

        // a string that consists only of whitespace becomes an empty string
        assertEquals("", StringUtilities.trim("   "));

        // internal whitespace is preserved
        assertEquals("a b c", StringUtilities.trim("  a b c  "));

        // ensure the original string is not mutated
        String original = "  foo  ";
        String trimmed = StringUtilities.trim(original);
        assertEquals("foo", trimmed);
        assertEquals("  foo  ", original);
    }
}
