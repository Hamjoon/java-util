package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_isEmpty_8_SDTest {

    @Test
    public void testIsEmpty() {
        // null is considered empty
        assertTrue(StringUtilities.isEmpty(null));

        // Empty string
        assertTrue(StringUtilities.isEmpty(""));

        // Whitespace only strings
        assertTrue(StringUtilities.isEmpty("   "));
        assertTrue(StringUtilities.isEmpty("\t\n\r"));

        // Non‑empty strings
        assertFalse(StringUtilities.isEmpty("a"));
        assertFalse(StringUtilities.isEmpty(" a "));
        assertFalse(StringUtilities.isEmpty("0"));

        // CharSequence implementations other than String
        CharSequence emptyBuilder = new StringBuilder("");
        assertTrue(StringUtilities.isEmpty(emptyBuilder));

        CharSequence whitespaceBuilder = new StringBuilder("  \t");
        assertTrue(StringUtilities.isEmpty(whitespaceBuilder));

        CharSequence nonEmptyBuilder = new StringBuilder("text");
        assertFalse(StringUtilities.isEmpty(nonEmptyBuilder));
    }
}
