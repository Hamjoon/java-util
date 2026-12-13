package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_trim_31_SBDTest {

    @Test
    public void testTrim() {
        // null input should return null
        assertNull(StringUtilities.trim(null));

        // string without whitespace remains unchanged
        assertEquals("abc", StringUtilities.trim("abc"));

        // leading and trailing spaces are removed
        assertEquals("abc", StringUtilities.trim("  abc  "));

        // tabs, newlines, carriage returns are trimmed
        assertEquals("abc", StringUtilities.trim("\t\nabc\r\n"));

        // control characters inside the string are not removed
        assertEquals("a\u001Fb", StringUtilities.trim("a\u001Fb"));

        // control characters at the ends (<= 32) are trimmed
        assertEquals("a\u001Fb", StringUtilities.trim("\u001Fa\u001Fb\u001F"));

        // string consisting only of whitespace becomes empty string
        assertEquals("", StringUtilities.trim("   "));

        // Hamcrest matcher example for a null character at each end
        assertThat(StringUtilities.trim("\u0000test\u0000"), Matchers.equalTo("test"));
    }
}
