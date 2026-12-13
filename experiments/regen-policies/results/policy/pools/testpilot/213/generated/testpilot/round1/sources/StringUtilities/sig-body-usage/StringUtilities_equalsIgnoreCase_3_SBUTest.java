package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsIgnoreCase_3_SBUTest {

    @Test
    public void testEqualsIgnoreCase() {
        // Same reference (including both null) should be true
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));
        String same = "CaseInsensitive";
        assertTrue(StringUtilities.equalsIgnoreCase(same, same));

        // One null, one non‑null should be false
        assertFalse(StringUtilities.equalsIgnoreCase(null, "text"));
        assertFalse(StringUtilities.equalsIgnoreCase("text", null));

        // Different lengths should be false
        assertFalse(StringUtilities.equalsIgnoreCase("short", "longer"));

        // Simple case‑insensitive matches
        assertTrue(StringUtilities.equalsIgnoreCase("Text", "text"));
        assertTrue(StringUtilities.equalsIgnoreCase("TeStInG", "tEsTiNg"));
        assertFalse(StringUtilities.equalsIgnoreCase("Text", "tex")); // length differs

        // Using other CharSequence implementations
        StringBuilder sb1 = new StringBuilder("StringBuilder");
        StringBuilder sb2 = new StringBuilder("stringbuilder");
        assertTrue(StringUtilities.equalsIgnoreCase(sb1, sb2));

        // Mixing String with StringBuffer
        StringBuffer sf = new StringBuffer("MiXeD");
        assertTrue(StringUtilities.equalsIgnoreCase("mixed", sf));

        // Custom CharSequence implementation
        CharSequence custom = new CharSequence() {
            private final String data = "CuStOm";
            @Override public int length() { return data.length(); }
            @Override public char charAt(int index) { return data.charAt(index); }
            @Override public CharSequence subSequence(int start, int end) { return data.subSequence(start, end); }
            @Override public String toString() { return data; }
        };
        assertTrue(StringUtilities.equalsIgnoreCase(custom, "custom"));
        assertFalse(StringUtilities.equalsIgnoreCase(custom, "different"));
    }
}
