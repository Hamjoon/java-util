package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_length_13_SBDUTest {

    @Test
    public void testLength() {
        // Null input should return 0
        assertEquals("Length of null should be 0", 0, StringUtilities.length(null));

        // Empty string should return 0
        assertEquals("Length of empty string should be 0", 0, StringUtilities.length(""));

        // Regular strings
        assertEquals("Length of \"abc\" should be 3", 3, StringUtilities.length("abc"));
        assertEquals("Length of \"Hello, World!\" should be 13", 13, StringUtilities.length("Hello, World!"));

        // String with Unicode characters (each surrogate pair counts as two char units in Java)
        assertEquals("Length of \"😀👍\" should be 4", 4, StringUtilities.length("😀👍"));
    }
}
