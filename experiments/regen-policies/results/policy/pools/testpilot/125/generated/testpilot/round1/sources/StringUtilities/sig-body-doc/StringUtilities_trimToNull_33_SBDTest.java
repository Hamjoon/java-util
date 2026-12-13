package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimToNull_33_SBDTest {

    @Test
    public void testTrimToNull() {
        // Null input should return null
        assertNull(StringUtilities.trimToNull(null));

        // Empty string should return null
        assertNull(StringUtilities.trimToNull(""));

        // Whitespace‑only string should return null
        assertNull(StringUtilities.trimToNull("   \t\n"));

        // String with leading/trailing whitespace should be trimmed
        assertEquals("abc", StringUtilities.trimToNull("  abc  "));

        // Internal whitespace must be preserved
        assertEquals("a b c", StringUtilities.trimToNull("  a b c  "));

        // Already trimmed string should be returned unchanged
        assertEquals("xyz", StringUtilities.trimToNull("xyz"));
    }
}
