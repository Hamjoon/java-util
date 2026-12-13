package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StringUtilities_trim_31_STest {

    @Test
    public void testTrim() {
        // Null input should return null
        assertNull("trim(null) should return null", StringUtilities.trim(null));

        // Empty string should remain empty
        assertEquals("trim(\"\") should return empty string", "", StringUtilities.trim(""));

        // String with no surrounding whitespace should be unchanged
        assertEquals("trim(\"abc\") should return \"abc\"", "abc", StringUtilities.trim("abc"));

        // Leading whitespace only
        assertEquals("trim(\"   abc\") should return \"abc\"", "abc", StringUtilities.trim("   abc"));

        // Trailing whitespace only
        assertEquals("trim(\"abc   \") should return \"abc\"", "abc", StringUtilities.trim("abc   "));

        // Both leading and trailing whitespace
        assertEquals("trim(\"  abc  \") should return \"abc\"", "abc", StringUtilities.trim("  abc  "));

        // Mixed whitespace characters (space, tab, newline)
        String mixed = "\t  \nabc\r\n  \t ";
        assertEquals("trim(mixed whitespace) should return \"abc\"", "abc", StringUtilities.trim(mixed));

        // String consisting only of whitespace should become empty string
        assertEquals("trim(\"   \\t\\n  \") should return empty string", "", StringUtilities.trim("   \t\n  "));
    }
}
