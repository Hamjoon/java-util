package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trim_30_SDTest {

    @Test
    public void testTrim() {
        // null input should return null
        assertNull(StringUtilities.trim(null));

        // empty string stays empty
        assertEquals("", StringUtilities.trim(""));

        // strings consisting only of whitespace become empty
        assertEquals("", StringUtilities.trim("   "));
        assertEquals("", StringUtilities.trim("\t\n\r\f "));

        // leading and trailing whitespace is removed
        assertEquals("abc", StringUtilities.trim("  abc  "));
        assertEquals("abc", StringUtilities.trim("\t\n abc \r\n"));

        // control characters (char <= 32) are trimmed from both ends
        String withControls = "\u0001\u0002abc\u0003\u0004";
        assertEquals("abc", StringUtilities.trim(withControls));

        // control characters inside the string are NOT removed
        String internalControls = "a\u0001b\u0002c";
        assertEquals(internalControls, StringUtilities.trim(internalControls));

        // string that needs no trimming should be returned unchanged (same reference)
        String noTrim = "HelloWorld";
        assertSame(noTrim, StringUtilities.trim(noTrim));
        assertEquals(noTrim, StringUtilities.trim(noTrim));
    }
}
