package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimToNull_32_SBDUTest {

    @Test
    public void testTrimToNull() {
        // null input should stay null
        assertNull(StringUtilities.trimToNull(null));

        // empty string should become null
        assertNull(StringUtilities.trimToNull(""));

        // whitespace‑only strings should become null
        assertNull(StringUtilities.trimToNull("   "));
        assertNull(StringUtilities.trimToNull("\t\n  "));

        // strings that contain non‑whitespace characters should be trimmed and returned
        assertEquals("abc", StringUtilities.trimToNull("  abc  "));
        assertEquals("a b c", StringUtilities.trimToNull("  a b c  "));
        assertEquals("text", StringUtilities.trimToNull("text"));
    }
}
