package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_isEmpty_8_SBDUTest {

    @Test
    public void testIsEmpty() {
        // null and empty strings
        assertTrue(StringUtilities.isEmpty(null));
        assertTrue(StringUtilities.isEmpty(""));

        // whitespace‑only strings
        assertTrue(StringUtilities.isEmpty("   "));
        assertTrue(StringUtilities.isEmpty("\t\n\r"));
        assertTrue(StringUtilities.isEmpty(" \t \n "));

        // non‑empty strings
        assertFalse(StringUtilities.isEmpty("a"));
        assertFalse(StringUtilities.isEmpty(" a "));
        assertFalse(StringUtilities.isEmpty("text"));

        // CharSequence implementations other than String
        StringBuilder sbEmpty = new StringBuilder();
        assertTrue(StringUtilities.isEmpty(sbEmpty));

        StringBuilder sbWhitespace = new StringBuilder(" \n\t ");
        assertTrue(StringUtilities.isEmpty(sbWhitespace));

        StringBuilder sbNonEmpty = new StringBuilder("builder");
        assertFalse(StringUtilities.isEmpty(sbNonEmpty));
    }
}
