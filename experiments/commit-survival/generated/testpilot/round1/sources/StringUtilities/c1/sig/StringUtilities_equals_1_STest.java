package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equals_1_STest {

    @Test
    public void testEquals() {
        // both null → true
        assertTrue(StringUtilities.equals(null, null));

        // one null → false
        assertFalse(StringUtilities.equals(null, "abc"));
        assertFalse(StringUtilities.equals("abc", null));

        // equal plain strings
        assertTrue(StringUtilities.equals("test", "test"));

        // different strings (case‑sensitive)
        assertFalse(StringUtilities.equals("test", "Test"));

        // equal StringBuilder instances (both implement CharSequence)
        StringBuilder sb1 = new StringBuilder("hello");
        StringBuilder sb2 = new StringBuilder("hello");
        assertTrue(StringUtilities.equals(sb1, sb2));

        // different content in StringBuilder
        StringBuilder sb3 = new StringBuilder("hello!");
        assertFalse(StringUtilities.equals(sb1, sb3));

        // different length
        assertFalse(StringUtilities.equals("abc", "abcd"));

        // empty strings
        assertTrue(StringUtilities.equals("", ""));

        // whitespace strings
        assertTrue(StringUtilities.equals(" ", " "));

        // custom CharSequence implementation equal to a String
        CharSequence cs1 = new CharSequence() {
            public int length() { return 3; }
            public char charAt(int index) { return "xyz".charAt(index); }
            public CharSequence subSequence(int start, int end) { return "xyz".subSequence(start, end); }
            public String toString() { return "xyz"; }
        };
        CharSequence cs2 = "xyz";
        assertTrue(StringUtilities.equals(cs1, cs2));

        // custom CharSequence not equal
        CharSequence cs3 = new CharSequence() {
            public int length() { return 3; }
            public char charAt(int index) { return "xyy".charAt(index); }
            public CharSequence subSequence(int start, int end) { return "xyy".subSequence(start, end); }
            public String toString() { return "xyy"; }
        };
        assertFalse(StringUtilities.equals(cs1, cs3));
    }
}
