package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_length_13_STest {

    @Test
    public void testLength() {
        // null should be treated as length 0
        assertEquals(0, StringUtilities.length(null));

        // empty string
        assertEquals(0, StringUtilities.length(""));

        // simple ASCII strings
        assertEquals(3, StringUtilities.length("abc"));
        assertEquals(5, StringUtilities.length("hello"));
        assertEquals(1, StringUtilities.length(" "));

        // Unicode surrogate pair (emoji) – counts as two char units
        String surrogate = "\uD83D\uDE00"; // 😀
        assertEquals(2, StringUtilities.length(surrogate));
    }
}
