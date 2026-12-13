package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimToEmpty_32_SUTest {

    @Test
    public void testTrimToEmpty() {
        // Null input should return empty string, not null
        assertEquals("null input should become empty string", "", StringUtilities.trimToEmpty(null));
        assertNotNull("result must never be null", StringUtilities.trimToEmpty(null));

        // Empty string stays empty
        assertEquals("empty string stays empty", "", StringUtilities.trimToEmpty(""));

        // Whitespace‑only strings become empty
        assertEquals("whitespace only becomes empty", "", StringUtilities.trimToEmpty("   \t\n  "));

        // Leading and trailing whitespace is removed
        assertEquals("leading/trailing spaces trimmed", "text", StringUtilities.trimToEmpty("  text  "));

        // Already trimmed string is unchanged
        assertEquals("already trimmed stays same", "already", StringUtilities.trimToEmpty("already"));

        // Internal whitespace is preserved
        assertEquals("internal spaces preserved", "a b c", StringUtilities.trimToEmpty("  a b c  "));
    }
}
