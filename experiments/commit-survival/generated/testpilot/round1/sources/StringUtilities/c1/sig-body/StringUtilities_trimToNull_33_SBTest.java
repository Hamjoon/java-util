package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimToNull_33_SBTest {

    @Test
    public void testTrimToNull() {
        // Null input should return null
        assertNull("trimToNull(null) should be null", StringUtilities.trimToNull(null));

        // Empty string should return null
        assertNull("trimToNull(\"\") should be null", StringUtilities.trimToNull(""));

        // Whitespace‑only strings should return null
        assertNull("trimToNull(\"   \") should be null", StringUtilities.trimToNull("   "));
        assertNull("trimToNull(\"\\t\\n\") should be null", StringUtilities.trimToNull("\t\n"));

        // Strings with leading/trailing whitespace should be trimmed
        assertEquals("trimToNull(\"  abc\") should be \"abc\"",
                     "abc", StringUtilities.trimToNull("  abc"));
        assertEquals("trimToNull(\"def  \") should be \"def\"",
                     "def", StringUtilities.trimToNull("def  "));
        assertEquals("trimToNull(\"  ghi  \") should be \"ghi\"",
                     "ghi", StringUtilities.trimToNull("  ghi  "));

        // Strings without any surrounding whitespace should be returned unchanged
        assertEquals("trimToNull(\"xyz\") should be \"xyz\"",
                     "xyz", StringUtilities.trimToNull("xyz"));
    }
}
