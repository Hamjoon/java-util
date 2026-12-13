package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trim_30_SBDTest {

    @Test
    public void testTrim() {
        // null input should return null
        assertNull(StringUtilities.trim(null));

        // empty string stays empty
        assertEquals("", StringUtilities.trim(""));

        // string with no leading/trailing whitespace remains unchanged (same reference)
        String noSpace = "abc";
        String result = StringUtilities.trim(noSpace);
        assertEquals("abc", result);
        assertSame(noSpace, result);

        // leading and trailing spaces are removed
        assertEquals("abc", StringUtilities.trim("  abc  "));

        // tabs, newlines and other control chars (<=32) are trimmed
        assertEquals("xyz", StringUtilities.trim("\t\n\r xyz \u0001\u001F"));

        // string consisting only of whitespace becomes empty string
        assertEquals("", StringUtilities.trim(" \t\n\r\f"));

        // internal whitespace is preserved
        assertEquals("a b c", StringUtilities.trim("  a b c  "));
    }
}
