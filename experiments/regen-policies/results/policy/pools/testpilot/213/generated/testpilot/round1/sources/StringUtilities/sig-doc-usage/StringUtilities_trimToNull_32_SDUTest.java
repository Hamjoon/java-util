package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimToNull_32_SDUTest {

    @Test
    public void testTrimToNull() {
        // Null input should return null
        assertNull("trimToNull(null) should return null", StringUtilities.trimToNull(null));

        // Empty string should return null
        assertNull("trimToNull(\"\") should return null", StringUtilities.trimToNull(""));

        // Whitespace‑only string should return null
        assertNull("trimToNull(\"   \") should return null", StringUtilities.trimToNull("   "));

        // String with surrounding whitespace should be trimmed and returned
        assertEquals("trimToNull(\"  text  \") should return \"text\"",
                "text", StringUtilities.trimToNull("  text  "));

        // String with internal spaces should retain them after trimming
        assertEquals("trimToNull(\" a b \") should return \"a b\"",
                "a b", StringUtilities.trimToNull(" a b "));
    }
}
