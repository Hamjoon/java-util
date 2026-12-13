package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trim_31_SBDTest {

    @Test
    public void testTrim() {
        // Null input should return null
        assertNull(StringUtilities.trim(null));

        // Empty string should stay empty
        assertEquals("", StringUtilities.trim(""));

        // Leading and trailing spaces are removed
        assertEquals("abc", StringUtilities.trim("   abc   "));

        // Control characters (<= 32) such as tab, newline, carriage‑return are trimmed
        assertEquals("xyz", StringUtilities.trim("\t\n xyz \r\n"));

        // Internal spaces are preserved
        assertEquals("a b c", StringUtilities.trim(" a b c "));

        // String consisting only of control characters becomes empty
        assertEquals("", StringUtilities.trim("\t \n\r"));

        // Non‑ASCII characters are unaffected except for surrounding whitespace
        assertEquals("ñá", StringUtilities.trim("  ñá  "));
    }
}
