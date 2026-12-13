package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equals_1_SBDUTest {

    @Test
    public void testEquals() {
        // Both null – should be true (reference equality shortcut)
        assertTrue(StringUtilities.equals(null, null));

        // Same reference (non‑null) – should be true
        String same = "identical";
        assertTrue(StringUtilities.equals(same, same));

        // One null, one non‑null – should be false
        assertFalse(StringUtilities.equals(null, "nonNull"));
        assertFalse(StringUtilities.equals("nonNull", null));

        // Different lengths – should be false
        assertFalse(StringUtilities.equals("short", "longer"));

        // Exact same content, both Strings – should be true
        assertTrue(StringUtilities.equals("text", "text"));

        // Case‑sensitive mismatch – should be false
        assertFalse(StringUtilities.equals("Text", "text"));

        // Same content, different CharSequence implementations – should be true
        StringBuilder sb = new StringBuilder("builder");
        StringBuffer sbuf = new StringBuffer("builder");
        assertTrue(StringUtilities.equals(sb, sbuf));

        // Same content, mixed String and CharSequence – should be true
        assertTrue(StringUtilities.equals(new StringBuilder("mix"), "mix"));
        assertTrue(StringUtilities.equals("mix", new StringBuffer("mix")));

        // Custom CharSequence implementation with same characters – should be true
        CharSequence custom = new CharSequence() {
            private final char[] data = {'c', 'u', 's', 't', 'o', 'm'};
            @Override public int length() { return data.length; }
            @Override public char charAt(int index) { return data[index]; }
            @Override public CharSequence subSequence(int start, int end) { return new String(data, start, end - start); }
            @Override public String toString() { return new String(data); }
        };
        assertTrue(StringUtilities.equals(custom, "custom"));

        // Custom CharSequence with different content – should be false
        CharSequence customDiff = new CharSequence() {
            private final String val = "different";
            @Override public int length() { return val.length(); }
            @Override public char charAt(int index) { return val.charAt(index); }
            @Override public CharSequence subSequence(int start, int end) { return val.subSequence(start, end); }
            @Override public String toString() { return val; }
        };
        assertFalse(StringUtilities.equals(customDiff, "custom"));
    }
}
