package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_length_13_SBTest {

    @Test
    public void testLength() {
        // Null input should return 0
        assertEquals("Length of null should be 0", 0, StringUtilities.length(null));

        // Empty string should return 0
        assertEquals("Length of empty string should be 0", 0, StringUtilities.length(""));

        // Regular ASCII string
        String ascii = "Hello, World!";
        assertEquals("Length of ASCII string is incorrect", ascii.length(),
                StringUtilities.length(ascii));

        // String containing Unicode characters (including surrogate pairs)
        String unicode = "😀👍🏽"; // 3 emoji, each represented by a surrogate pair (2 char units)
        int expectedUnicodeLength = unicode.length(); // counts char units, not code points
        assertEquals("Length of Unicode string (char units) is incorrect",
                expectedUnicodeLength, StringUtilities.length(unicode));

        // String with mixed content
        String mixed = "abc😀def";
        assertEquals("Length of mixed string is incorrect", mixed.length(),
                StringUtilities.length(mixed));
    }
}
