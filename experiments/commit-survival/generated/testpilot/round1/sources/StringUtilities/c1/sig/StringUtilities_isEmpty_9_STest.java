package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_isEmpty_9_STest {

    @Test
    public void testIsEmpty() {
        // Null should be considered empty
        assertTrue("null should be empty", StringUtilities.isEmpty(null));

        // Empty string should be considered empty
        assertTrue("empty string should be empty", StringUtilities.isEmpty(""));

        // Strings containing any character (including whitespace) should NOT be considered empty
        assertFalse("single space should not be empty", StringUtilities.isEmpty(" "));
        assertFalse("non‑empty word should not be empty", StringUtilities.isEmpty("abc"));
        assertFalse("string with leading/trailing spaces should not be empty", StringUtilities.isEmpty(" abc "));
    }
}
