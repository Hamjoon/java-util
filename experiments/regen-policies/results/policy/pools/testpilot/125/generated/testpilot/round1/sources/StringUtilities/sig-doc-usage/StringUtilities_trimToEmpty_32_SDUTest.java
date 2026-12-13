package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimToEmpty_32_SDUTest {

    @Test
    public void testTrimToEmpty() {
        // null input should yield empty string, not null
        assertEquals("", StringUtilities.trimToEmpty(null));
        assertNotNull(StringUtilities.trimToEmpty(null));

        // empty string stays empty
        assertEquals("", StringUtilities.trimToEmpty(""));

        // whitespace-only strings become empty
        assertEquals("", StringUtilities.trimToEmpty("   "));
        assertEquals("", StringUtilities.trimToEmpty("\t\n\r  "));

        // normal strings are trimmed
        assertEquals("text", StringUtilities.trimToEmpty("  text  "));
        assertEquals("text", StringUtilities.trimToEmpty("\ttext\n"));
        assertEquals("a b c", StringUtilities.trimToEmpty("  a b c  "));
    }
}
