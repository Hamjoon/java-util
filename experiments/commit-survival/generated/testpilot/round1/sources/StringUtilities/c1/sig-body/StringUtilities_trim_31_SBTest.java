package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trim_31_SBTest {

    @Test
    public void testTrim() {
        // Null input should return null
        assertNull(StringUtilities.trim(null));

        // Leading and trailing spaces are removed
        assertEquals("abc", StringUtilities.trim("  abc  "));

        // String without surrounding whitespace is unchanged
        assertEquals("def", StringUtilities.trim("def"));

        // String consisting only of whitespace becomes an empty string
        assertEquals("", StringUtilities.trim("   "));

        // Various whitespace characters (tabs, newlines, carriage returns) are trimmed
        assertEquals("ghi", StringUtilities.trim("\n\tghi\r\n"));
    }
}
