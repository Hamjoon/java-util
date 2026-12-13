package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimToNull_32_SBUTest {

    @Test
    public void testTrimToNull() {
        // null input should stay null
        assertNull("trimToNull(null) should return null", StringUtilities.trimToNull(null));

        // empty string should become null
        assertNull("trimToNull(\"\") should return null", StringUtilities.trimToNull(""));

        // whitespace‑only strings should become null
        assertNull("trimToNull(\"   \") should return null", StringUtilities.trimToNull("   "));
        assertNull("trimToNull(\"\\t\\n  \") should return null", StringUtilities.trimToNull("\t\n  "));

        // strings that contain non‑whitespace characters should be trimmed and returned
        assertEquals("trimToNull(\"  abc  \") should return \"abc\"",
                     "abc", StringUtilities.trimToNull("  abc  "));

        // internal whitespace must be preserved
        assertEquals("trimToNull(\"  a b c  \") should return \"a b c\"",
                     "a b c", StringUtilities.trimToNull("  a b c  "));

        // already trimmed strings should be returned unchanged
        assertEquals("trimToNull(\"text\") should return \"text\"",
                     "text", StringUtilities.trimToNull("text"));
    }
}
