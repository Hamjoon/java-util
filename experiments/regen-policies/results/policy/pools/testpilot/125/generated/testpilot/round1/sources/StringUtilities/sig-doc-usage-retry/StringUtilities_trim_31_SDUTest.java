package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link StringUtilities#trim(String)}.
 */
public class StringUtilities_trim_31_SDUTest {

    @Test
    public void testTrim() {
        // null input should return null
        assertNull("trim(null) should return null", StringUtilities.trim(null));

        // empty string should stay empty
        assertEquals("trim(\"\") should return empty string", "", StringUtilities.trim(""));

        // string with only whitespace (space, tab, newline) should become empty
        assertEquals("trim(\"  \\t\\n \") should return empty string",
                "", StringUtilities.trim("  \t\n "));

        // leading and trailing whitespace should be removed, interior whitespace preserved
        assertEquals("trim(\"  hello world  \") should trim only ends",
                "hello world", StringUtilities.trim("  hello world  "));

        // control characters (ASCII <= 32) at the ends should be trimmed
        String controlChars = "\u0001\u001F\u0020test\u0000\u001E";
        assertEquals("trim should remove control characters at both ends",
                "test", StringUtilities.trim(controlChars));

        // string with no trim‑able characters should be returned unchanged
        String unchanged = "NoTrimNeeded!";
        assertSame("trim on a string without trim‑able chars should return the same instance",
                unchanged, StringUtilities.trim(unchanged));

        // verify that the method behaves like String#trim for typical cases using Hamcrest matcher
        // Use escape sequences instead of Unicode escapes to avoid source‑level newline insertion.
        String original = "\t\n  sample text \r\f";
        String expected = original.trim(); // reference behavior
        assertThat("trim should behave like String#trim()",
                StringUtilities.trim(original), Matchers.is(expected));
    }
}
