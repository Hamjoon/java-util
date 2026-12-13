package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trim_30_STest {

    @Test
    public void testTrim() {
        // null input should return null
        assertNull("trim(null) should return null", StringUtilities.trim(null));

        // empty string should stay empty
        assertEquals("trim(\"\") should return empty string", "", StringUtilities.trim(""));

        // string without surrounding whitespace should be unchanged
        assertEquals("trim(\"abc\") should return \"abc\"", "abc", StringUtilities.trim("abc"));

        // leading and trailing spaces are removed
        assertEquals("trim(\" abc \") should return \"abc\"", "abc", StringUtilities.trim(" abc "));

        // mixed whitespace characters (space, tab, newline, carriage return) are removed
        assertEquals(
                "trim(\"\\t\\n abc \\r\\n\") should return \"abc\"",
                "abc",
                StringUtilities.trim("\t\n abc \r\n")
        );

        // internal whitespace should be preserved
        assertEquals(
                "trim(\" a b c \") should return \"a b c\"",
                "a b c",
                StringUtilities.trim(" a b c ")
        );
    }
}
