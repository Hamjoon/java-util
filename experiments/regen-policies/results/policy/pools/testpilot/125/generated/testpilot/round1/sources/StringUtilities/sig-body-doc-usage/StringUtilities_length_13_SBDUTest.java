package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_length_13_SBDUTest {

    @Test
    public void testLength() {
        // null input should return 0
        assertEquals(0, StringUtilities.length(null));

        // empty string
        assertEquals(0, StringUtilities.length(""));

        // regular ASCII string
        assertEquals(5, StringUtilities.length("Hello"));

        // Unicode surrogate pair (emoji) – counts as two char units in Java
        assertEquals(2, StringUtilities.length("😀"));

        // large string (1,000 characters)
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            sb.append('a');
        }
        assertEquals(1000, StringUtilities.length(sb.toString()));
    }
}
