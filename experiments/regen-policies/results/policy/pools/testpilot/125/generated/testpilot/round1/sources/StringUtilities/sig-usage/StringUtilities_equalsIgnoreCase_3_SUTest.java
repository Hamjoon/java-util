package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsIgnoreCase_3_SUTest {

    @Test
    public void testEqualsIgnoreCase() {
        // Both null – should be considered equal
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));

        // One null, one non‑null – should be false
        assertFalse(StringUtilities.equalsIgnoreCase(null, "text"));
        assertFalse(StringUtilities.equalsIgnoreCase("text", null));

        // Empty CharSequences – should be true
        assertTrue(StringUtilities.equalsIgnoreCase("", ""));
        assertTrue(StringUtilities.equalsIgnoreCase(new StringBuilder(), new StringBuffer()));

        // Same content, same case – true
        assertTrue(StringUtilities.equalsIgnoreCase("Simple", "Simple"));

        // Same content, different case – true
        assertTrue(StringUtilities.equalsIgnoreCase("CaseInsensitive", "caseinsensitive"));
        assertTrue(StringUtilities.equalsIgnoreCase("MiXeD", "mixed"));
        assertTrue(StringUtilities.equalsIgnoreCase(new StringBuilder("Builder"), "builder"));
        assertTrue(StringUtilities.equalsIgnoreCase(new StringBuffer("Buffer"), "BUFFER"));

        // Different lengths – false
        assertFalse(StringUtilities.equalsIgnoreCase("short", "shorter"));
        assertFalse(StringUtilities.equalsIgnoreCase("Java", "JavaScript"));

        // Same length but different characters – false
        assertFalse(StringUtilities.equalsIgnoreCase("abcd", "abce"));
        assertFalse(StringUtilities.equalsIgnoreCase("Test", "tEsts"));
    }
}
