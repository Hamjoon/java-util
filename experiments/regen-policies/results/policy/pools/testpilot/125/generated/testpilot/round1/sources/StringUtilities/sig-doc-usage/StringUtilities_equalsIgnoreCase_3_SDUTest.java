package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsIgnoreCase_3_SDUTest {

    @Test
    public void testEqualsIgnoreCase() {
        // Both null → true
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));

        // One null, one non‑null → false
        assertFalse(StringUtilities.equalsIgnoreCase(null, "text"));
        assertFalse(StringUtilities.equalsIgnoreCase("text", null));

        // Same content, same case
        assertTrue(StringUtilities.equalsIgnoreCase("HelloWorld", "HelloWorld"));

        // Same content, different case
        assertTrue(StringUtilities.equalsIgnoreCase("HelloWorld", "helloworld"));
        assertTrue(StringUtilities.equalsIgnoreCase("HELLO", "hello"));
        assertTrue(StringUtilities.equalsIgnoreCase("Java", "jAvA"));

        // Different strings
        assertFalse(StringUtilities.equalsIgnoreCase("Hello", "World"));
        assertFalse(StringUtilities.equalsIgnoreCase("Test", "TesTt"));

        // Empty strings
        assertTrue(StringUtilities.equalsIgnoreCase("", ""));
        assertFalse(StringUtilities.equalsIgnoreCase("", "nonempty"));
        assertFalse(StringUtilities.equalsIgnoreCase("nonempty", ""));

        // Different CharSequence implementations
        StringBuilder sb1 = new StringBuilder("CaseInsensitive");
        StringBuilder sb2 = new StringBuilder("caseinsensitive");
        assertTrue(StringUtilities.equalsIgnoreCase(sb1, sb2));

        // Mixed CharSequence types
        StringBuffer sbf = new StringBuffer("MiXeD");
        CharSequence cs = "mixed";
        assertTrue(StringUtilities.equalsIgnoreCase(sbf, cs));

        // Unicode case folding (Å vs å)
        assertTrue(StringUtilities.equalsIgnoreCase("\u00C5", "\u00E5"));

        // Verify inputs are not altered
        String original = "Original";
        String copy = new String(original);
        assertTrue(StringUtilities.equalsIgnoreCase(original, copy));
        assertEquals("Original", original);
        assertEquals("Original", copy);
    }
}
