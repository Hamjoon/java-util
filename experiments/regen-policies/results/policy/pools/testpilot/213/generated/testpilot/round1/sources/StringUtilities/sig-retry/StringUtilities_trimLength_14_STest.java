package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimLength_14_STest {

    @Test
    public void testTrimLength() {
        // null input should be treated as empty string
        assertEquals("null should yield length 0", 0, StringUtilities.trimLength(null));

        // empty string
        assertEquals("empty string should yield length 0", 0, StringUtilities.trimLength(""));

        // string containing only whitespace characters
        assertEquals("whitespace only should yield length 0", 0, StringUtilities.trimLength("   \t\n\r"));

        // string with leading and trailing whitespace
        assertEquals("leading/trailing whitespace should be trimmed", 3, StringUtilities.trimLength("  abc  "));

        // string with internal whitespace (should be preserved)
        // After trimming leading/trailing spaces, the string becomes "a b" which has length 3.
        assertEquals("internal whitespace should be counted", 3, StringUtilities.trimLength(" a b "));

        // string with Unicode whitespace (e.g., non‑breaking space)
        assertEquals("Unicode whitespace should be trimmed", 4, StringUtilities.trimLength("\u00A0test\u00A0"));
    }
}
