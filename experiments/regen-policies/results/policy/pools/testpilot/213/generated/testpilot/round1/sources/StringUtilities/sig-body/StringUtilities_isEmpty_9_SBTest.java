package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_isEmpty_9_SBTest {

    @Test
    public void testIsEmpty() {
        // Null should be considered empty
        assertTrue("null should be empty", StringUtilities.isEmpty(null));

        // Empty string should be considered empty
        assertTrue("empty string should be empty", StringUtilities.isEmpty(""));

        // Strings containing only ASCII whitespace should be considered empty
        assertTrue("space only should be empty", StringUtilities.isEmpty("   "));
        assertTrue("tab and newline only should be empty", StringUtilities.isEmpty("\t\n\r"));

        // Strings containing Unicode whitespace should be considered empty
        assertTrue("Unicode whitespace should be empty", StringUtilities.isEmpty("\u2003\u3000"));

        // Non‑empty strings should not be considered empty
        assertFalse("non‑whitespace character should not be empty", StringUtilities.isEmpty("a"));
        assertFalse("mixed content should not be empty", StringUtilities.isEmpty(" a "));
        assertFalse("numeric string should not be empty", StringUtilities.isEmpty("123"));
    }
}
