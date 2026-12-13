package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equals_2_SUTest {

    @Test
    public void testEquals() {
        // Both null – should be considered equal
        assertTrue("Both null should be equal", StringUtilities.equals(null, null));

        // One null – should be false
        assertFalse("null vs non‑null should be false", StringUtilities.equals(null, "text"));
        assertFalse("non‑null vs null should be false", StringUtilities.equals("text", null));

        // Identical literals
        assertTrue("Exact same literal strings should be equal", StringUtilities.equals("text", "text"));

        // Different case – case‑sensitive comparison
        assertFalse("Different case should be false", StringUtilities.equals("Text", "text"));

        // Different content
        assertFalse("Different content should be false", StringUtilities.equals("abc", "def"));

        // Same content, different objects
        String s1 = new String("same");
        String s2 = new String("same");
        assertTrue("Different String objects with same content should be equal", StringUtilities.equals(s1, s2));

        // Empty strings
        assertTrue("Two empty strings should be equal", StringUtilities.equals("", ""));
        assertFalse("Empty string vs non‑empty should be false", StringUtilities.equals("", "nonempty"));
        assertFalse("Non‑empty vs empty should be false", StringUtilities.equals("nonempty", ""));

        // Strings with leading/trailing whitespace – no trimming performed
        assertFalse("Whitespace differences should cause inequality", StringUtilities.equals(" text ", "text"));
    }
}
