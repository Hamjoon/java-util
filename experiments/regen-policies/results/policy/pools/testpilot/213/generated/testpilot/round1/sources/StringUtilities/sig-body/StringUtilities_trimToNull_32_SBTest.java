package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimToNull_32_SBTest {

    @Test
    public void testTrimToNull() {
        // null input should stay null
        assertNull("trimToNull(null) should return null", StringUtilities.trimToNull(null));

        // empty string and whitespace‑only strings should become null
        assertNull("trimToNull(\"\") should return null", StringUtilities.trimToNull(""));
        assertNull("trimToNull(\"   \") should return null", StringUtilities.trimToNull("   "));
        assertNull("trimToNull(\"\\t\\n\\r\") should return null", StringUtilities.trimToNull("\t\n\r"));

        // strings with non‑whitespace characters should be trimmed but not become null
        assertEquals("abc", StringUtilities.trimToNull("abc"));
        assertEquals("abc", StringUtilities.trimToNull("  abc"));
        assertEquals("abc", StringUtilities.trimToNull("abc  "));
        assertEquals("abc", StringUtilities.trimToNull("  abc  "));
        assertEquals("a b c", StringUtilities.trimToNull("  a b c  "));

        // verify that internal whitespace is preserved
        String original = " \t  hello world \n ";
        String expected = "hello world";
        assertEquals(expected, StringUtilities.trimToNull(original));
    }
}
