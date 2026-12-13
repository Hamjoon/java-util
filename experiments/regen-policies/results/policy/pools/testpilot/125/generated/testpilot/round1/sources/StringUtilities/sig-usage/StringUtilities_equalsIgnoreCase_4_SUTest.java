package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsIgnoreCase_4_SUTest {

    @Test
    public void testEqualsIgnoreCase() {
        // Both arguments null – should be considered equal
        assertTrue("Both null should be equal", StringUtilities.equalsIgnoreCase(null, null));

        // One argument null – should be false
        assertFalse("Null vs non‑null should be false", StringUtilities.equalsIgnoreCase(null, "text"));
        assertFalse("Non‑null vs null should be false", StringUtilities.equalsIgnoreCase("text", null));

        // Exact same strings (same case) – true
        assertTrue("Identical strings should be equal", StringUtilities.equalsIgnoreCase("text", "text"));

        // Different case – true
        assertTrue("Different case should be equal", StringUtilities.equalsIgnoreCase("Text", "text"));
        assertTrue("All upper vs all lower should be equal", StringUtilities.equalsIgnoreCase("HELLO", "hello"));
        assertTrue("Mixed case should be equal", StringUtilities.equalsIgnoreCase("HeLLo WoRLd", "hEllo wOrLd"));

        // Different content – false
        assertFalse("Different strings should not be equal", StringUtilities.equalsIgnoreCase("text", "other"));
        assertFalse("Same length but different characters", StringUtilities.equalsIgnoreCase("abc", "abd"));

        // Empty strings – true
        assertTrue("Two empty strings should be equal", StringUtilities.equalsIgnoreCase("", ""));
        // Empty vs non‑empty – false
        assertFalse("Empty vs non‑empty should be false", StringUtilities.equalsIgnoreCase("", "nonempty"));
        assertFalse("Non‑empty vs empty should be false", StringUtilities.equalsIgnoreCase("nonempty", ""));

        // Strings containing whitespace – case is ignored but whitespace is not trimmed
        assertTrue("Whitespace preserved, case ignored", StringUtilities.equalsIgnoreCase("  Text  ", "  text  "));
        assertFalse("Whitespace differences should cause false", StringUtilities.equalsIgnoreCase(" Text", "Text "));
    }
}
