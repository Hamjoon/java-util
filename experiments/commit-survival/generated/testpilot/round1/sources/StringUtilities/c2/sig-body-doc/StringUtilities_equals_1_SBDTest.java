package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringUtilities#equals(CharSequence, CharSequence)}.
 */
public class StringUtilities_equals_1_SBDTest {

    @Test
    public void testEquals() {
        // both null → true
        assertTrue(StringUtilities.equals(null, null));

        // one null → false
        assertFalse(StringUtilities.equals(null, "abc"));
        assertFalse(StringUtilities.equals(new StringBuilder("abc"), null));

        // equal plain strings (case‑sensitive) → true
        assertTrue(StringUtilities.equals("hello", "hello"));
        // different case → false
        assertFalse(StringUtilities.equals("Hello", "hello"));

        // different lengths → false
        assertFalse(StringUtilities.equals("abc", "abcd"));

        // equal CharSequence implementations → true
        assertTrue(StringUtilities.equals(new StringBuilder("test"), new StringBuilder("test")));
        assertTrue(StringUtilities.equals(new StringBuffer("test"), new StringBuilder("test")));

        // unequal CharSequence implementations → false
        assertFalse(StringUtilities.equals(new StringBuilder("test1"), new StringBuilder("test2")));

        // custom CharSequence that mimics a String → true
        CharSequence cs1 = new CharSequence() {
            public int length() { return 3; }
            public char charAt(int index) { return "xyz".charAt(index); }
            public CharSequence subSequence(int start, int end) { return "xyz".subSequence(start, end); }
            public String toString() { return "xyz"; }
        };
        CharSequence cs2 = new CharSequence() {
            public int length() { return 3; }
            public char charAt(int index) { return "xyz".charAt(index); }
            public CharSequence subSequence(int start, int end) { return "xyz".subSequence(start, end); }
            public String toString() { return "xyz"; }
        };
        assertTrue(StringUtilities.equals(cs1, cs2));

        // Mockito mock to verify length check short‑circuit
        CharSequence mock1 = Mockito.mock(CharSequence.class);
        CharSequence mock2 = Mockito.mock(CharSequence.class);
        Mockito.when(mock1.length()).thenReturn(2);
        Mockito.when(mock2.length()).thenReturn(3);
        assertFalse(StringUtilities.equals(mock1, mock2));
        Mockito.verify(mock1, Mockito.atLeastOnce()).length();
        Mockito.verify(mock2, Mockito.atLeastOnce()).length();
    }
}
