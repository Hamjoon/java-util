package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link StringUtilities#equalsIgnoreCase(CharSequence, CharSequence)}.
 */
public class StringUtilities_equalsIgnoreCase_3_STest {

    @Test
    public void testEqualsIgnoreCase() {
        // Both null → true
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));

        // One null, one non‑null → false
        assertFalse(StringUtilities.equalsIgnoreCase(null, "abc"));
        assertFalse(StringUtilities.equalsIgnoreCase("abc", null));

        // Empty strings
        assertTrue(StringUtilities.equalsIgnoreCase("", ""));
        assertTrue(StringUtilities.equalsIgnoreCase(new StringBuilder(), new StringBuilder()));

        // Same reference
        String s = "TeSt";
        assertTrue(StringUtilities.equalsIgnoreCase(s, s));

        // Different case, same characters
        assertTrue(StringUtilities.equalsIgnoreCase("Test", "test"));
        assertTrue(StringUtilities.equalsIgnoreCase("TeSt", "tEsT"));
        assertTrue(StringUtilities.equalsIgnoreCase(new StringBuilder("AbC"), "aBc"));

        // Different lengths
        assertFalse(StringUtilities.equalsIgnoreCase("abc", "ab"));
        assertFalse(StringUtilities.equalsIgnoreCase("abcd", "abcde"));

        // Same length, different characters
        assertFalse(StringUtilities.equalsIgnoreCase("abc", "abd"));
        assertFalse(StringUtilities.equalsIgnoreCase(new StringBuilder("xyz"), "xyZ1"));

        // Unicode characters (case‑insensitive)
        assertTrue(StringUtilities.equalsIgnoreCase("Straße", "STRASSE")); // ß → SS in German locale‑independent comparison
        assertTrue(StringUtilities.equalsIgnoreCase("\u212A", "k")); // Kelvin sign K equals 'k' case‑insensitively

        // Verify that a custom CharSequence implementation works
        CharSequence custom = new CharSequence() {
            private final String data = "CuStOm";
            @Override public int length() { return data.length(); }
            @Override public char charAt(int index) { return data.charAt(index); }
            @Override public CharSequence subSequence(int start, int end) { return data.subSequence(start, end); }
            @Override public String toString() { return data; }
        };
        assertTrue(StringUtilities.equalsIgnoreCase(custom, "custom"));
        assertFalse(StringUtilities.equalsIgnoreCase(custom, "cust0m"));
    }
}
