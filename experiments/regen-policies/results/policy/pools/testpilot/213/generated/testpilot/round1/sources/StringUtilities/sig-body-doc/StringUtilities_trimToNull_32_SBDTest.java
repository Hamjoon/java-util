package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimToNull_32_SBDTest {

    @Test
    public void testTrimToNull() {
        // Null input should return null
        assertNull(StringUtilities.trimToNull(null));

        // Empty string should return null
        assertNull(StringUtilities.trimToNull(""));

        // Whitespace‑only strings should return null
        assertNull(StringUtilities.trimToNull("   "));
        assertNull(StringUtilities.trimToNull("\t\n\r  "));

        // Strings with surrounding whitespace should be trimmed and returned
        assertEquals("abc", StringUtilities.trimToNull("  abc  "));
        assertEquals("line", StringUtilities.trimToNull("\n\t line \r\n"));

        // Strings that contain internal whitespace are not altered except for trimming ends
        assertEquals("a b c", StringUtilities.trimToNull(" a b c "));
        assertEquals("x y", StringUtilities.trimToNull("\t x y \n"));

        // Strings without any surrounding whitespace are returned unchanged
        assertEquals("xyz", StringUtilities.trimToNull("xyz"));
    }
}
