package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimToNull_33_STest {

    @Test
    public void testTrimToNull() {
        // Null input should return null
        assertNull("trimToNull(null) should be null", StringUtilities.trimToNull(null));

        // Empty string should return null
        assertNull("trimToNull(\"\") should be null", StringUtilities.trimToNull(""));

        // Strings that contain only whitespace (space, tab, newline, etc.) should return null
        assertNull("trimToNull(\"   \") should be null", StringUtilities.trimToNull("   "));
        assertNull("trimToNull(\"\\t\\n\\r\") should be null", StringUtilities.trimToNull("\t\n\r"));
        assertNull("trimToNull(\"  \\t  \\n \") should be null", StringUtilities.trimToNull("  \t  \n "));

        // Strings with leading/trailing whitespace should be trimmed but not become null
        assertEquals("trimToNull(\"  abc\") should be \"abc\"",
                "abc", StringUtilities.trimToNull("  abc"));
        assertEquals("trimToNull(\"abc  \") should be \"abc\"",
                "abc", StringUtilities.trimToNull("abc  "));
        assertEquals("trimToNull(\"  abc  \") should be \"abc\"",
                "abc", StringUtilities.trimToNull("  abc  "));

        // Strings with internal whitespace should retain that whitespace
        assertEquals("trimToNull(\"a b c\") should be \"a b c\"",
                "a b c", StringUtilities.trimToNull("a b c"));
        assertEquals("trimToNull(\"  a b c  \") should be \"a b c\"",
                "a b c", StringUtilities.trimToNull("  a b c  "));

        // Non‑ASCII characters should be handled correctly
        assertEquals("trimToNull(\"  café  \") should be \"café\"",
                "café", StringUtilities.trimToNull("  café  "));
    }
}
