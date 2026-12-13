package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equals_2_SUTest {

    @Test
    public void testEquals() {
        // Both strings are null – should be considered equal
        assertTrue("Both null should be equal", StringUtilities.equals(null, null));

        // One null, one non‑null – should be false
        assertFalse("null vs non‑null should be false", StringUtilities.equals(null, "text"));
        assertFalse("non‑null vs null should be false", StringUtilities.equals("text", null));

        // Identical non‑null strings – should be true
        assertTrue("Identical strings should be equal", StringUtilities.equals("text", "text"));
        assertTrue("Empty strings should be equal", StringUtilities.equals("", ""));

        // Different strings – should be false
        assertFalse("Different strings should not be equal", StringUtilities.equals("text", "other"));
        assertFalse("Case‑sensitive comparison should fail", StringUtilities.equals("Text", "text"));

        // Strings with same content but different object references – should be true
        String s1 = new String("same");
        String s2 = new String("same");
        assertTrue("Different objects with same content should be equal", StringUtilities.equals(s1, s2));

        // Strings containing whitespace – should be compared exactly
        assertTrue("Whitespace‑only strings should be equal", StringUtilities.equals(" ", " "));
        assertFalse("Whitespace differences should be false", StringUtilities.equals(" text ", "text"));
    }
}
