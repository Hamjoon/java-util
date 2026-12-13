package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimToNull_33_SDTest {

    @Test
    public void testTrimToNull() {
        // null input should return null
        assertNull(StringUtilities.trimToNull(null));

        // empty string should return null
        assertNull(StringUtilities.trimToNull(""));

        // whitespace‑only string should return null
        assertNull(StringUtilities.trimToNull("   \t\n  "));

        // string with leading/trailing whitespace should be trimmed
        assertEquals("abc", StringUtilities.trimToNull("  abc  "));

        // internal whitespace must be preserved, only outer whitespace trimmed
        assertEquals("a b c", StringUtilities.trimToNull(" a b c "));

        // already trimmed string should be returned unchanged
        assertEquals("xyz", StringUtilities.trimToNull("xyz"));
    }
}
