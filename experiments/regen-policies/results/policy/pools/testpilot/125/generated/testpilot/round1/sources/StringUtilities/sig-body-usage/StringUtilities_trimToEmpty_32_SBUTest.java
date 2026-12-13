package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimToEmpty_32_SBUTest {

    @Test
    public void testTrimToEmpty() {
        // Null input should return an empty string
        assertEquals("", StringUtilities.trimToEmpty(null));

        // Input consisting only of whitespace should become empty after trim
        assertEquals("", StringUtilities.trimToEmpty("   \t\n  "));

        // Leading and trailing whitespace should be removed
        assertEquals("text", StringUtilities.trimToEmpty("  text  "));

        // Internal whitespace must be preserved
        assertEquals("a b c", StringUtilities.trimToEmpty("  a b c  "));

        // Already trimmed string should be returned unchanged
        assertEquals("already", StringUtilities.trimToEmpty("already"));
    }
}
