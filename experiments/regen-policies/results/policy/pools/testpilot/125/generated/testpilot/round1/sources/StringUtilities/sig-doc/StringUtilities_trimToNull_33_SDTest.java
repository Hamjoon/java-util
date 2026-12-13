package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimToNull_33_SDTest {

    @Test
    public void testTrimToNull() {
        // Null input should return null
        assertNull(StringUtilities.trimToNull(null));

        // Empty string should return null
        assertNull(StringUtilities.trimToNull(""));

        // Whitespace‑only string should return null
        assertNull(StringUtilities.trimToNull("   "));
        assertNull(StringUtilities.trimToNull("\t\n\r"));

        // Strings with surrounding whitespace should be trimmed and returned
        assertEquals("abc", StringUtilities.trimToNull(" abc "));
        assertEquals("a b c", StringUtilities.trimToNull(" a b c "));
        assertEquals("test", StringUtilities.trimToNull("\n\t test \r"));

        // Strings that are already trimmed should be returned unchanged
        assertEquals("alreadyTrimmed", StringUtilities.trimToNull("alreadyTrimmed"));
    }
}
