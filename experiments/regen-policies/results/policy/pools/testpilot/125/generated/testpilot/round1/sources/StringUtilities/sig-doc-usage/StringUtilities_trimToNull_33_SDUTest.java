package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimToNull_33_SDUTest {

    @Test
    public void testTrimToNull() {
        // Null input should stay null
        assertNull("trimToNull(null) should return null", StringUtilities.trimToNull(null));

        // Empty string should become null
        assertNull("trimToNull(\"\") should return null", StringUtilities.trimToNull(""));

        // Whitespace‑only strings should become null
        assertNull("trimToNull(\"   \") should return null", StringUtilities.trimToNull("   "));
        assertNull("trimToNull(\"\\t\\n \") should return null", StringUtilities.trimToNull("\t\n "));

        // Strings with surrounding whitespace should be trimmed and not become null
        assertEquals("trimToNull(\"  text  \") should return \"text\"",
                     "text", StringUtilities.trimToNull("  text  "));
        assertEquals("trimToNull(\" a b \") should return \"a b\"",
                     "a b", StringUtilities.trimToNull(" a b "));

        // Already trimmed strings should be returned unchanged
        assertEquals("trimToNull(\"hello\") should return \"hello\"",
                     "hello", StringUtilities.trimToNull("hello"));
    }
}
