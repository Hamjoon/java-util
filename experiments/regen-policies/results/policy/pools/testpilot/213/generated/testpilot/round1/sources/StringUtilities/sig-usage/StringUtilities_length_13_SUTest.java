package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_length_13_SUTest {

    @Test
    public void testLength() {
        // Null input should be treated as empty and return 0
        assertEquals("Length of null should be 0", 0, StringUtilities.length(null));

        // Empty string
        assertEquals("Length of empty string should be 0", 0, StringUtilities.length(""));

        // Simple ASCII string
        assertEquals("Length of \"abc\" should be 3", 3, StringUtilities.length("abc"));

        // String with spaces – spaces count as characters
        assertEquals("Length of \" a b \" should be 5", 5, StringUtilities.length(" a b "));

        // Unicode character outside BMP (emoji) – counts as two UTF‑16 code units
        assertEquals("Length of emoji \"😀\" should be 2 (surrogate pair)", 2, StringUtilities.length("😀"));
    }
}
