package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimToEmpty_31_SBUTest {

    @Test
    public void testTrimToEmpty() {
        // Null input should return the constant EMPTY (which is an empty string)
        assertEquals("", StringUtilities.trimToEmpty(null));

        // Input with only whitespace should be trimmed to empty string
        assertEquals("", StringUtilities.trimToEmpty("   "));
        assertEquals("", StringUtilities.trimToEmpty("\t\n\r"));

        // Input with leading and trailing whitespace should be trimmed
        assertEquals("text", StringUtilities.trimToEmpty("  text  "));
        assertEquals("a b c", StringUtilities.trimToEmpty("  a b c  "));

        // Input without any surrounding whitespace should be returned unchanged
        assertEquals("alreadyTrimmed", StringUtilities.trimToEmpty("alreadyTrimmed"));

        // Input with internal whitespace should preserve internal spaces
        assertEquals("a b  c", StringUtilities.trimToEmpty("  a b  c  "));
    }
}
