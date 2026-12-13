package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_isEmpty_8_SDTest {

    @Test
    public void testIsEmpty() {
        // null should be considered empty
        assertTrue(StringUtilities.isEmpty(null));

        // Empty string
        assertTrue(StringUtilities.isEmpty(""));

        // Whitespace only strings
        assertTrue(StringUtilities.isEmpty("   "));
        assertTrue(StringUtilities.isEmpty("\t\n\r"));

        // Non‑empty strings (including leading/trailing whitespace)
        assertFalse(StringUtilities.isEmpty(" a "));
        assertFalse(StringUtilities.isEmpty("text"));

        // CharSequence implementations other than String
        StringBuilder sbEmpty = new StringBuilder();
        assertTrue(StringUtilities.isEmpty(sbEmpty));

        StringBuilder sbWhite = new StringBuilder("   ");
        assertTrue(StringUtilities.isEmpty(sbWhite));

        StringBuilder sbNonEmpty = new StringBuilder("hello");
        assertFalse(StringUtilities.isEmpty(sbNonEmpty));
    }
}
