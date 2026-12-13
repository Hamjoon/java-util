package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equals_1_SBTest {

    @Test
    public void testEquals() {
        // Same reference (including both null) should be true
        assertTrue(StringUtilities.equals(null, null));
        String same = "identical";
        assertTrue(StringUtilities.equals(same, same));

        // One null, one non‑null should be false
        assertFalse(StringUtilities.equals(null, "nonnull"));
        assertFalse(StringUtilities.equals("nonnull", null));

        // Different lengths should be false
        assertFalse(StringUtilities.equals("short", "longer"));

        // Same content, both Strings
        assertTrue(StringUtilities.equals("abc", "abc"));
        // Same content, both StringBuilders (non‑String CharSequence)
        assertTrue(StringUtilities.equals(new StringBuilder("builder"), new StringBuilder("builder")));

        // Same content, mixed CharSequence types
        assertTrue(StringUtilities.equals(new StringBuilder("mix"), "mix"));
        assertTrue(StringUtilities.equals("mix", new StringBuilder("mix")));

        // Different content, same length
        assertFalse(StringUtilities.equals("abcd", "abce"));
        assertFalse(StringUtilities.equals(new StringBuilder("1234"), new StringBuilder("1244")));

        // Verify step‑wise comparison works for non‑String CharSequence
        CharSequence cs1 = new CharSequence() {
            private final char[] data = {'x', 'y', 'z'};
            public int length() { return data.length; }
            public char charAt(int index) { return data[index]; }
            public CharSequence subSequence(int start, int end) { return new String(data, start, end - start); }
            public String toString() { return new String(data); }
        };
        CharSequence cs2 = new CharSequence() {
            private final char[] data = {'x', 'y', 'a'};
            public int length() { return data.length; }
            public char charAt(int index) { return data[index]; }
            public CharSequence subSequence(int start, int end) { return new String(data, start, end - start); }
            public String toString() { return new String(data); }
        };
        assertFalse(StringUtilities.equals(cs1, cs2));
    }
}
