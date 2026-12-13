package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsIgnoreCase_4_SBUTest {

    @Test
    public void testEqualsIgnoreCase() {
        // Both null – should be considered equal
        assertTrue("Both null should be equal", StringUtilities.equalsIgnoreCase(null, null));

        // One null – should be false
        assertFalse("null vs non‑null should be false", StringUtilities.equalsIgnoreCase(null, "text"));
        assertFalse("non‑null vs null should be false", StringUtilities.equalsIgnoreCase("text", null));

        // Exact same string (case‑sensitive) – true
        assertTrue("Identical strings should be equal", StringUtilities.equalsIgnoreCase("text", "text"));

        // Different case – true
        assertTrue("Different case should be equal", StringUtilities.equalsIgnoreCase("Text", "text"));
        assertTrue("All caps vs lower case should be equal", StringUtilities.equalsIgnoreCase("TEXT", "text"));
        assertTrue("Mixed case should be equal", StringUtilities.equalsIgnoreCase("TeStInG", "testing"));

        // Different content – false
        assertFalse("Different content should be false", StringUtilities.equalsIgnoreCase("Text1", "text"));
        assertFalse("Whitespace difference should be false", StringUtilities.equalsIgnoreCase(" ", ""));
        assertFalse("Trailing space difference should be false", StringUtilities.equalsIgnoreCase("text ", "text"));

        // Empty strings – true
        assertTrue("Empty strings should be equal", StringUtilities.equalsIgnoreCase("", ""));
        assertTrue("Space vs space should be equal", StringUtilities.equalsIgnoreCase(" ", " "));

        // Unicode case folding (Latin capital I with dot vs small i) – true according to Java's case‑insensitive compare
        assertTrue("Unicode case folding should be equal", StringUtilities.equalsIgnoreCase("\u0130", "i"));
    }
}
