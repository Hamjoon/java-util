package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trim_31_SDTest {

    @Test
    public void testTrim() {
        // null input should return null
        assertNull(StringUtilities.trim(null));

        // empty string stays empty
        assertEquals("", StringUtilities.trim(""));

        // strings consisting only of whitespace become empty
        assertEquals("", StringUtilities.trim("   "));
        assertEquals("", StringUtilities.trim("\t\n\r "));

        // normal trimming of leading/trailing whitespace
        assertEquals("abc", StringUtilities.trim(" abc "));
        assertEquals("abc", StringUtilities.trim("\t\nabc\r\n"));
        assertEquals("a b", StringUtilities.trim(" a b "));

        // control characters (code point <= 32) are trimmed as well
        assertEquals("test", StringUtilities.trim("\u001Ftest\u001F"));
    }
}
