package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StringUtilities_equals_1_SBUTest {

    @Test
    public void testEquals() {
        // both null -> true (same reference)
        assertTrue(StringUtilities.equals(null, null));

        // one null, one non‑null -> false
        assertFalse(StringUtilities.equals(null, "text"));
        assertFalse(StringUtilities.equals("text", null));

        // same object reference (non‑null) -> true
        String same = "same";
        assertTrue(StringUtilities.equals(same, same));

        // equal strings, same length, case‑sensitive -> true
        assertTrue(StringUtilities.equals("hello", "hello"));

        // different strings, same length, case‑sensitive -> false
        assertFalse(StringUtilities.equals("Hello", "hello"));

        // different length strings -> false
        assertFalse(StringUtilities.equals("short", "longer"));

        // empty strings -> true
        assertTrue(StringUtilities.equals("", ""));

        // String vs StringBuilder with same content -> true
        StringBuilder sb = new StringBuilder("builder");
        assertTrue(StringUtilities.equals("builder", sb));

        // Two StringBuilders with same content -> true
        StringBuilder sb1 = new StringBuilder("builder");
        StringBuilder sb2 = new StringBuilder("builder");
        assertTrue(StringUtilities.equals(sb1, sb2));

        // StringBuilder vs String with different content -> false
        assertFalse(StringUtilities.equals(new StringBuilder("abc"), "abd"));

        // Verify step‑wise comparison works for non‑String CharSequence
        CharSequence cs1 = new CharSequence() {
            private final char[] data = {'a', 'b', 'c'};
            public int length() { return data.length; }
            public char charAt(int index) { return data[index]; }
            public CharSequence subSequence(int start, int end) { return new String(data, start, end - start); }
            public String toString() { return new String(data); }
        };
        CharSequence cs2 = new CharSequence() {
            private final char[] data = {'a', 'b', 'c'};
            public int length() { return data.length; }
            public char charAt(int index) { return data[index]; }
            public CharSequence subSequence(int start, int end) { return new String(data, start, end - start); }
            public String toString() { return new String(data); }
        };
        assertTrue(StringUtilities.equals(cs1, cs2));

        // Different content in custom CharSequence -> false
        CharSequence cs3 = new CharSequence() {
            private final char[] data = {'a', 'b', 'd'};
            public int length() { return data.length; }
            public char charAt(int index) { return data[index]; }
            public CharSequence subSequence(int start, int end) { return new String(data, start, end - start); }
            public String toString() { return new String(data); }
        };
        assertFalse(StringUtilities.equals(cs1, cs3));
    }
}
