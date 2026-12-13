package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsWithTrim_6_SBUTest {

    @Test
    public void testEqualsWithTrim() {
        // Both strings are null – should be true
        assertTrue(StringUtilities.equalsWithTrim(null, null));

        // One null, one non‑null – should be false
        assertFalse(StringUtilities.equalsWithTrim(null, "text"));
        assertFalse(StringUtilities.equalsWithTrim("text", null));

        // Simple trim handling
        assertTrue(StringUtilities.equalsWithTrim(" text ", "text"));
        assertTrue(StringUtilities.equalsWithTrim("\tHello\n", "Hello"));
        assertTrue(StringUtilities.equalsWithTrim("   ", "")); // both become empty after trim

        // Case‑sensitivity after trim
        assertFalse(StringUtilities.equalsWithTrim("Text", "text"));
        assertTrue(StringUtilities.equalsWithTrim("Text", "Text"));

        // Identical strings without extra whitespace
        assertTrue(StringUtilities.equalsWithTrim("sample", "sample"));
        assertTrue(StringUtilities.equalsWithTrim("", ""));
    }
}
