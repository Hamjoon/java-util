package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_isEmpty_8_SDUTest {

    @Test
    public void testIsEmpty() {
        // null input
        assertTrue(StringUtilities.isEmpty(null));

        // empty CharSequence
        assertTrue(StringUtilities.isEmpty(""));
        assertTrue(StringUtilities.isEmpty(new StringBuilder()));

        // whitespace‑only CharSequence
        assertTrue(StringUtilities.isEmpty("   "));
        assertTrue(StringUtilities.isEmpty("\t\n\r"));
        assertTrue(StringUtilities.isEmpty(new StringBuilder(" \t ")));

        // non‑empty CharSequence
        assertFalse(StringUtilities.isEmpty("a"));
        assertFalse(StringUtilities.isEmpty(" a "));
        assertFalse(StringUtilities.isEmpty("test"));
        assertFalse(StringUtilities.isEmpty(new StringBuilder("content")));
    }
}
