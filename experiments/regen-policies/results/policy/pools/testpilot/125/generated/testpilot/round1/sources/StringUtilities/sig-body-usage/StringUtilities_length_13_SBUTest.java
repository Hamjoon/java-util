package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_length_13_SBUTest {

    @Test
    public void testLength() {
        // Null input should yield 0
        assertEquals("Length of null should be 0", 0, StringUtilities.length(null));

        // Empty string should also yield 0
        assertEquals("Length of empty string should be 0", 0, StringUtilities.length(""));

        // Regular non‑null string
        assertEquals("Length of \"Hello\" should be 5", 5, StringUtilities.length("Hello"));

        // Unicode characters (each counts as one char in Java)
        assertEquals("Length of \"éø\" should be 2", 2, StringUtilities.length("éø"));
    }
}
