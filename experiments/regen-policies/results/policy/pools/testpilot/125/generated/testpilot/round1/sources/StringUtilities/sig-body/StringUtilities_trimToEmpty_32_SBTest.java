package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimToEmpty_32_SBTest {

    @Test
    public void testTrimToEmpty() {
        // Null input should return an empty string (the constant EMPTY)
        assertEquals("", StringUtilities.trimToEmpty(null));

        // Empty string should remain empty
        assertEquals("", StringUtilities.trimToEmpty(""));

        // String containing only whitespace should be trimmed to empty
        assertEquals("", StringUtilities.trimToEmpty("   "));
        assertEquals("", StringUtilities.trimToEmpty("\t\n\r"));

        // String with leading and trailing whitespace should be trimmed
        assertEquals("abc", StringUtilities.trimToEmpty("  abc  "));
        assertEquals("a b c", StringUtilities.trimToEmpty("\ta b c\n"));

        // String without any surrounding whitespace should be unchanged
        assertEquals("xyz", StringUtilities.trimToEmpty("xyz"));
    }
}
