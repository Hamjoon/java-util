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
        // 1. Null input should return null.
        assertNull("Trimming null should return null", StringUtilities.trim(null));

        // 2. Leading and trailing spaces are removed.
        String spaced = "   hello world   ";
        assertEquals("hello world", StringUtilities.trim(spaced));

        // 3. Control characters (<= 32) at the ends are removed.
        String control = "\t\n\r  test string \u0001\u0002";
        // \u0001 and \u0002 are control characters and should be trimmed.
        assertEquals("test string", StringUtilities.trim(control));

        // 4. A string already trimmed should be returned unchanged (same instance).
        String already = "noTrim";
        assertSame("Already trimmed string should be the same instance", already, StringUtilities.trim(already));

        // 5. A string consisting only of whitespace/control characters becomes an empty string.
        String onlySpaces = " \t\n\r ";
        assertEquals("String of only whitespace should become empty", "", StringUtilities.trim(onlySpaces));
    }
}
