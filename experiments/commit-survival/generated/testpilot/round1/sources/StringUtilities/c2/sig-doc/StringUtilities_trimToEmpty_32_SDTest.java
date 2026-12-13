package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimToEmpty_32_SDTest {

    @Test
    public void testTrimToEmpty() {
        // Null input should return an empty string
        assertEquals("", StringUtilities.trimToEmpty(null));

        // Empty string remains empty
        assertEquals("", StringUtilities.trimToEmpty(""));

        // Strings containing only whitespace become empty after trimming
        assertEquals("", StringUtilities.trimToEmpty("   "));
        assertEquals("", StringUtilities.trimToEmpty("\t\n\r"));

        // Strings without surrounding whitespace are returned unchanged
        assertEquals("abc", StringUtilities.trimToEmpty("abc"));

        // Leading and trailing whitespace should be removed
        assertEquals("abc", StringUtilities.trimToEmpty("  abc  "));
        assertEquals("a b c", StringUtilities.trimToEmpty(" a b c "));

        // Mixed whitespace characters are also trimmed correctly
        assertEquals("xyz", StringUtilities.trimToEmpty("\n\t xyz \r"));
    }
}
