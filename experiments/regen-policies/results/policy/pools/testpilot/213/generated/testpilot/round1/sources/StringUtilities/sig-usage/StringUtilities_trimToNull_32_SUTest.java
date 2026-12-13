package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimToNull_32_SUTest {

    @Test
    public void testTrimToNull() {
        // Null input should return null
        assertNull(StringUtilities.trimToNull(null));

        // Empty or whitespace‑only strings should return null
        assertNull(StringUtilities.trimToNull(""));
        assertNull(StringUtilities.trimToNull("   "));
        assertNull(StringUtilities.trimToNull("\t\n\r"));

        // Strings with surrounding whitespace should be trimmed and returned
        assertEquals("text", StringUtilities.trimToNull("  text  "));

        // Internal whitespace must be preserved
        assertEquals("a b c", StringUtilities.trimToNull("  a b c  "));

        // Strings without surrounding whitespace are returned unchanged
        assertEquals("already", StringUtilities.trimToNull("already"));
    }
}
