package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_equals_1_STest {

    @Test
    public void testEquals() {
        // Both null should be considered equal
        assertTrue(StringUtilities.equals(null, null));

        // One null and one non‑null should be false
        assertFalse(StringUtilities.equals(null, "abc"));
        assertFalse(StringUtilities.equals(new StringBuilder("abc"), null));

        // Identical strings
        assertTrue(StringUtilities.equals("test", "test"));

        // Different strings (case‑sensitive)
        assertFalse(StringUtilities.equals("test", "Test"));
        // Different lengths
        assertFalse(StringUtilities.equals("test", "testing"));

        // Different CharSequence implementations with same content
        CharSequence cs1 = new StringBuilder("hello");
        CharSequence cs2 = new StringBuffer("hello");
        assertTrue(StringUtilities.equals(cs1, cs2));

        // Same length but different content
        CharSequence cs3 = new StringBuilder("hello");
        CharSequence cs4 = new StringBuilder("world");
        assertFalse(StringUtilities.equals(cs3, cs4));

        // Custom CharSequence implementation
        CharSequence custom = new CharSequence() {
            @Override public int length() { return 3; }
            @Override public char charAt(int index) { return "abc".charAt(index); }
            @Override public CharSequence subSequence(int start, int end) { return "abc".subSequence(start, end); }
            @Override public String toString() { return "abc"; }
        };
        assertTrue(StringUtilities.equals(custom, "abc"));
        // Same letters but different case – should be false
        assertFalse(StringUtilities.equals(custom, "ABC"));
    }
}
