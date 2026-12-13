package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_length_13_SBTest {

    @Test
    public void testLength() {
        // Null input should return 0
        assertEquals(0, StringUtilities.length(null));

        // Empty string should return 0
        assertEquals(0, StringUtilities.length(""));

        // Regular ASCII string
        assertEquals(5, StringUtilities.length("Hello"));

        // Unicode character that is represented by a surrogate pair (length 2 in Java)
        assertEquals(2, StringUtilities.length("😀"));

        // Longer string – compare with String.length() directly
        String sample = "Cedar Software";
        assertEquals(sample.length(), StringUtilities.length(sample));
    }
}
