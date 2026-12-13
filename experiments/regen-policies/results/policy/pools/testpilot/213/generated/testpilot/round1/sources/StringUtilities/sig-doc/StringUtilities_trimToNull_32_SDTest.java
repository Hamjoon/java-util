package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimToNull_32_SDTest {

    @Test
    public void testTrimToNull() {
        // Null input should return null
        assertNull(StringUtilities.trimToNull(null));

        // Empty string should return null
        assertNull(StringUtilities.trimToNull(""));

        // Whitespace‑only string should return null
        assertNull(StringUtilities.trimToNull("   \t\n"));

        // Non‑empty strings should be trimmed and returned
        assertEquals("abc", StringUtilities.trimToNull(" abc "));
        assertEquals("a b", StringUtilities.trimToNull("  a b  "));
        assertEquals("x",   StringUtilities.trimToNull("\nx\t"));
    }
}
