package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimToEmpty_32_SBTest {

    @Test
    public void testTrimToEmpty() {
        // null input should return the EMPTY constant (empty string)
        assertEquals(StringUtilities.EMPTY, StringUtilities.trimToEmpty(null));

        // empty string stays empty
        assertEquals("", StringUtilities.trimToEmpty(""));

        // string containing only whitespace becomes empty
        assertEquals("", StringUtilities.trimToEmpty("   \t\n"));

        // leading and trailing whitespace are removed
        assertEquals("abc", StringUtilities.trimToEmpty("  abc  "));

        // string without surrounding whitespace is unchanged
        assertEquals("xyz", StringUtilities.trimToEmpty("xyz"));

        // internal whitespace is preserved
        assertEquals("a b", StringUtilities.trimToEmpty(" a b "));
    }
}
