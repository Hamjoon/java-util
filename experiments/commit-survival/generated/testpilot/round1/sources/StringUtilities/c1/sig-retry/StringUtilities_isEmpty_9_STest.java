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

        // Strings containing only whitespace are considered empty by StringUtilities.isEmpty
        assertTrue("single space should be empty", StringUtilities.isEmpty(" "));
        assertTrue("string with only spaces should be empty", StringUtilities.isEmpty("   "));

        // Strings containing any non‑whitespace character should NOT be considered empty
        assertFalse("non‑empty word should not be empty", StringUtilities.isEmpty("abc"));
        assertFalse("string with leading/trailing spaces should not be empty", StringUtilities.isEmpty(" abc "));
    }
}
