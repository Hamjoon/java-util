package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equals_1_SBDTest {

    @Test
    public void testEquals() {
        // both null -> true
        assertTrue(StringUtilities.equals(null, null));

        // one null, one non‑null -> false
        assertFalse(StringUtilities.equals(null, "abc"));
        assertFalse(StringUtilities.equals(new StringBuilder("abc"), null));

        // identical String instances -> true
        assertTrue(StringUtilities.equals("hello", "hello"));

        // different String values -> false
        assertFalse(StringUtilities.equals("hello", "world"));

        // case‑sensitive check
        assertFalse(StringUtilities.equals("Test", "test"));

        // same length, different content -> false
        assertFalse(StringUtilities.equals("abcd", "abce"));

        // different length -> false
        assertFalse(StringUtilities.equals("abc", "abcd"));

        // String vs StringBuilder with same content -> true
        assertTrue(StringUtilities.equals("builder", new StringBuilder("builder")));

        // StringBuilder vs StringBuffer with same content -> true
        assertTrue(StringUtilities.equals(new StringBuilder("buffer"), new StringBuffer("buffer")));

        // Custom CharSequence implementation with same content -> true
        CharSequence custom = new CharSequence() {
            private final String data = "custom";
            @Override public int length() { return data.length(); }
            @Override public char charAt(int index) { return data.charAt(index); }
            @Override public CharSequence subSequence(int start, int end) { return data.subSequence(start, end); }
            @Override public String toString() { return data; }
        };
        assertTrue(StringUtilities.equals(custom, "custom"));
        assertTrue(StringUtilities.equals("custom", custom));

        // Custom CharSequence with different content -> false
        CharSequence customDiff = new CharSequence() {
            private final String data = "different";
            @Override public int length() { return data.length(); }
            @Override public char charAt(int index) { return data.charAt(index); }
            @Override public CharSequence subSequence(int start, int end) { return data.subSequence(start, end); }
            @Override public String toString() { return data; }
        };
        assertFalse(StringUtilities.equals(customDiff, "custom"));
    }
}
