package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimToEmpty_32_SBTest {

    @Test
    public void testTrimToEmpty() {
        // Null input should return the EMPTY constant (which is an empty string)
        assertEquals("", StringUtilities.trimToEmpty(null));

        // Empty string should stay empty
        assertEquals("", StringUtilities.trimToEmpty(""));

        // String with only whitespace should be trimmed to empty
        assertEquals("", StringUtilities.trimToEmpty("   "));
        assertEquals("", StringUtilities.trimToEmpty("\t\n\r"));

        // String with leading and trailing whitespace should be trimmed
        assertEquals("abc", StringUtilities.trimToEmpty("  abc  "));
        assertEquals("a b c", StringUtilities.trimToEmpty("\ta b c\n"));

        // String without any surrounding whitespace should be returned unchanged
        assertEquals("noTrim", StringUtilities.trimToEmpty("noTrim"));

        // Verify that the returned string is a new instance when trimming occurs
        String original = "  spaced  ";
        String trimmed = StringUtilities.trimToEmpty(original);
        assertEquals("spaced", trimmed);
        assertNotSame(original, trimmed);
    }
}
