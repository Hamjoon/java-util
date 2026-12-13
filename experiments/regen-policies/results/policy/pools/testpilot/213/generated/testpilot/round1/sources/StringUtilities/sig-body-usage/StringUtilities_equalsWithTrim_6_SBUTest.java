package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsWithTrim_6_SBUTest {

    @Test
    public void testEqualsWithTrim() {
        // Both null → true
        assertTrue(StringUtilities.equalsWithTrim(null, null));

        // One null, one non‑null → false
        assertFalse(StringUtilities.equalsWithTrim(null, "text"));
        assertFalse(StringUtilities.equalsWithTrim("text", null));

        // Simple trim equality
        assertTrue(StringUtilities.equalsWithTrim(" text ", "text"));
        assertTrue(StringUtilities.equalsWithTrim("\ttext\n", "text"));

        // Both strings become empty after trim
        assertTrue(StringUtilities.equalsWithTrim("   ", ""));
        assertTrue(StringUtilities.equalsWithTrim("\n\r\t", ""));

        // Different content after trim
        assertFalse(StringUtilities.equalsWithTrim("text1 ", "text2"));
        assertFalse(StringUtilities.equalsWithTrim(" a ", "b"));

        // Internal whitespace is not removed by trim
        assertTrue(StringUtilities.equalsWithTrim("a b", "a b"));
        assertFalse(StringUtilities.equalsWithTrim("a b", "ab"));
    }
}
