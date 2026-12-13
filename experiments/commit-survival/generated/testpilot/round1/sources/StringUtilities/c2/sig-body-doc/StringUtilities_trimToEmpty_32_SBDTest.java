package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimToEmpty_32_SBDTest {

    @Test
    public void testTrimToEmpty() {
        // null input should return an empty string
        assertEquals("", StringUtilities.trimToEmpty(null));

        // empty string remains empty
        assertEquals("", StringUtilities.trimToEmpty(""));

        // string consisting only of whitespace becomes empty after trim
        assertEquals("", StringUtilities.trimToEmpty("   \t\n\r"));

        // string without surrounding whitespace is returned unchanged
        assertEquals("abc", StringUtilities.trimToEmpty("abc"));

        // leading and trailing whitespace is removed
        assertEquals("abc", StringUtilities.trimToEmpty("  abc  "));
        assertEquals("a b c", StringUtilities.trimToEmpty("\ta b c\n"));
    }
}
