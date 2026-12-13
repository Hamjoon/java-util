package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimToNull_33_SBTest {

    @Test
    public void testTrimToNull() {
        // null input should stay null
        assertNull("trimToNull(null) should return null", StringUtilities.trimToNull(null));

        // empty string should become null
        assertNull("trimToNull(\"\") should return null", StringUtilities.trimToNull(""));

        // whitespace‑only string should become null
        assertNull("trimToNull(\"   \\t\\n\") should return null", StringUtilities.trimToNull("   \t\n"));

        // string with leading/trailing whitespace should be trimmed
        assertEquals("trimToNull(\"  abc  \") should return \"abc\"",
                "abc", StringUtilities.trimToNull("  abc  "));

        // string without surrounding whitespace should be returned unchanged
        assertEquals("trimToNull(\"abc\") should return \"abc\"",
                "abc", StringUtilities.trimToNull("abc"));

        // internal whitespace must be preserved after trimming
        assertEquals("trimToNull(\" a b \") should return \"a b\"",
                "a b", StringUtilities.trimToNull(" a b "));
    }
}
