package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equals_1_STest {

    @Test
    public void testEquals() {
        // Both null should be considered equal
        assertTrue(StringUtilities.equals(null, null));

        // One null and one non‑null should be false
        assertFalse(StringUtilities.equals(null, "abc"));
        assertFalse(StringUtilities.equals(new StringBuilder("abc"), null));

        // Simple equal strings
        assertTrue(StringUtilities.equals("test", "test"));

        // Equality across different CharSequence implementations
        assertTrue(StringUtilities.equals(new StringBuilder("hello"), "hello"));
        assertTrue(StringUtilities.equals("world", new StringBuffer("world")));

        // Empty CharSequences
        assertTrue(StringUtilities.equals("", new StringBuilder()));
        assertTrue(StringUtilities.equals(new StringBuilder(), new StringBuffer()));

        // Different lengths or content should be false
        assertFalse(StringUtilities.equals("abc", "abcd"));
        assertFalse(StringUtilities.equals(new StringBuilder("abc"), "abC"));

        // Custom CharSequence implementation – equal case
        CharSequence customEqual = new CharSequence() {
            @Override public int length() { return 3; }
            @Override public char charAt(int index) { return "xyz".charAt(index); }
            @Override public CharSequence subSequence(int start, int end) { return "xyz".subSequence(start, end); }
            @Override public String toString() { return "xyz"; }
        };
        assertTrue(StringUtilities.equals(customEqual, "xyz"));

        // Custom CharSequence implementation – not equal case
        CharSequence customNotEqual = new CharSequence() {
            @Override public int length() { return 3; }
            @Override public char charAt(int index) { return "xyy".charAt(index); }
            @Override public CharSequence subSequence(int start, int end) { return "xyy".subSequence(start, end); }
            @Override public String toString() { return "xyy"; }
        };
        assertFalse(StringUtilities.equals(customEqual, customNotEqual));
    }
}
