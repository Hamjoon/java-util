package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equals_1_SBUTest {

    @Test
    public void testEquals() {
        // both null -> true (same reference)
        assertTrue("Both null should be equal", StringUtilities.equals(null, null));

        // one null, one non‑null -> false
        assertFalse("null vs non‑null should be false", StringUtilities.equals(null, "abc"));
        assertFalse("non‑null vs null should be false", StringUtilities.equals("abc", null));

        // identical String instances -> true
        assertTrue("Identical strings should be equal", StringUtilities.equals("text", "text"));

        // case‑sensitive mismatch -> false
        assertFalse("Case‑sensitive mismatch should be false", StringUtilities.equals("Text", "text"));

        // different lengths -> false
        assertFalse("Different lengths should be false", StringUtilities.equals("abc", "abcd"));

        // StringBuilder vs StringBuilder with same content -> true
        assertTrue("StringBuilder with same content should be equal",
                StringUtilities.equals(new StringBuilder("hello"), new StringBuilder("hello")));

        // StringBuilder vs String with same content -> true
        assertTrue("StringBuilder vs String with same content should be equal",
                StringUtilities.equals(new StringBuilder("world"), "world"));

        // StringBuilder vs String with different content -> false
        assertFalse("StringBuilder vs String with different content should be false",
                StringUtilities.equals(new StringBuilder("world"), "World"));

        // Custom CharSequence implementation with same content -> true
        CharSequence cs1 = new CharSequence() {
            private final String data = "custom";
            public int length() { return data.length(); }
            public char charAt(int index) { return data.charAt(index); }
            public CharSequence subSequence(int start, int end) { return data.subSequence(start, end); }
            public String toString() { return data; }
        };
        CharSequence cs2 = new CharSequence() {
            private final String data = "custom";
            public int length() { return data.length(); }
            public char charAt(int index) { return data.charAt(index); }
            public CharSequence subSequence(int start, int end) { return data.subSequence(start, end); }
            public String toString() { return data; }
        };
        assertTrue("Two custom CharSequences with same content should be equal",
                StringUtilities.equals(cs1, cs2));

        // Custom CharSequence vs String with same content -> true
        assertTrue("Custom CharSequence vs String with same content should be equal",
                StringUtilities.equals(cs1, "custom"));
    }
}
