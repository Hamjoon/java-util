package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_length_13_SBUTest {

    @Test
    public void testLength() {
        // null input should return 0
        assertEquals(0, StringUtilities.length(null));

        // empty string
        assertEquals(0, StringUtilities.length(""));

        // regular ASCII string
        String ascii = "Hello, World!";
        assertEquals(ascii.length(), StringUtilities.length(ascii));

        // string with whitespace only
        String spaces = "   ";
        assertEquals(spaces.length(), StringUtilities.length(spaces));

        // string with Unicode characters (emoji, surrogate pair)
        // The emoji 😀 is represented by a surrogate pair, so the total
        // number of char units is 4 (A + surrogate pair + B)
        String unicode = "A\uD83D\uDE00B";
        assertEquals(unicode.length(), StringUtilities.length(unicode));
        assertEquals(4, StringUtilities.length(unicode));

        // string containing newline and tab characters
        String special = "Line1\nLine2\tEnd";
        assertEquals(special.length(), StringUtilities.length(special));
    }
}
