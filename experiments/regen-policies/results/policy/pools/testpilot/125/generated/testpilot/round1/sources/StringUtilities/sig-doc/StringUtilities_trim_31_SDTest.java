package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_trim_31_SDTest {

    @Test
    public void testTrim() {
        // null input should return null
        assertNull(StringUtilities.trim(null));

        // string without surrounding control characters is unchanged
        assertEquals("abc", StringUtilities.trim("abc"));

        // leading and trailing spaces are removed
        assertEquals("abc", StringUtilities.trim("  abc  "));

        // control characters (<= 32) such as tab, newline, carriage‑return, etc. are removed
        assertEquals("abc", StringUtilities.trim("\t\n\r abc \u0001\u001F "));

        // internal whitespace is preserved
        assertEquals("a b c", StringUtilities.trim("  a b c  "));

        // a string consisting only of control characters becomes an empty string
        assertEquals("", StringUtilities.trim("\t\n\r "));

        // characters with code point > 32 are not trimmed
        assertEquals("é", StringUtilities.trim("\u00E9"));

        // demonstrate Hamcrest matcher usage
        assertThat(StringUtilities.trim("  hello  "), Matchers.is("hello"));
    }
}
