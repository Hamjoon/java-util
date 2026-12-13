package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StringUtilities_trim_31_SBTest {

    @Test
    public void testTrim() {
        // null input should return null
        assertNull("trim(null) should return null", StringUtilities.trim(null));

        // empty string should stay empty
        assertEquals("trim(\"\") should return empty string", "", StringUtilities.trim(""));

        // string consisting only of whitespace should become empty
        assertEquals("trim(\"   \") should return empty string", "", StringUtilities.trim("   "));

        // leading and trailing whitespace should be removed
        assertEquals("trim(\"  abc  \") should return \"abc\"", "abc", StringUtilities.trim("  abc  "));

        // internal whitespace must be preserved
        assertEquals("trim(\" a b c \") should preserve internal spaces", "a b c", StringUtilities.trim(" a b c "));

        // tabs, newlines and carriage returns are trimmed like any other whitespace
        assertEquals("trim(\"\\n\\txyz\\r\\n\") should return \"xyz\"", "xyz", StringUtilities.trim("\n\txyz\r\n"));
    }
}
