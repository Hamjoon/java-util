package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_trim_31_STest {

    @Test
    public void testTrim() {
        // null input should return null
        assertNull("trim(null) should return null", StringUtilities.trim(null));

        // empty string stays empty
        assertEquals("trim(\"\") should return empty string", "", StringUtilities.trim(""));

        // string consisting only of spaces becomes empty
        assertEquals("trim(\"   \") should return empty string", "", StringUtilities.trim("   "));

        // leading and trailing spaces are removed
        assertEquals("trim(\"  abc  \") should trim spaces", "abc", StringUtilities.trim("  abc  "));

        // mixed whitespace characters (tab, newline, carriage‑return) are trimmed
        String mixed = "\t\n\r  hello world \r\n\t ";
        assertEquals("trim mixed whitespace", "hello world", StringUtilities.trim(mixed));

        // Unicode whitespace (EM SPACE, EN SPACE) is NOT trimmed by StringUtilities.trim
        // (Java's String.trim only removes characters <= '\u0020')
        String unicode = "\u2003\u2002test\u2002\u2003";
        assertEquals("trim Unicode whitespace – should remain unchanged", unicode, StringUtilities.trim(unicode));

        // internal whitespace must be preserved
        String internal = "a b  c";
        assertEquals("internal whitespace unchanged", internal, StringUtilities.trim(internal));

        // verify immutability – original string is unchanged
        String original = "  keep  ";
        String result = StringUtilities.trim(original);
        assertEquals("result is trimmed", "keep", result);
        assertEquals("original string unchanged", "  keep  ", original);
    }
}
