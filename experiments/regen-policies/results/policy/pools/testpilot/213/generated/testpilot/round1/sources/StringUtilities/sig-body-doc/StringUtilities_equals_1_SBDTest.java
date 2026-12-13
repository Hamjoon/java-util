package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equals_1_SBDTest {

    @Test
    public void testEquals() {
        // both null -> true
        assertTrue(StringUtilities.equals(null, null));

        // one null -> false
        assertFalse(StringUtilities.equals(null, "abc"));
        assertFalse(StringUtilities.equals(new StringBuilder("abc"), null));

        // equal plain strings -> true
        assertTrue(StringUtilities.equals("hello", "hello"));

        // case‑sensitive mismatch -> false
        assertFalse(StringUtilities.equals("hello", "Hello"));

        // equal CharSequences of different concrete types -> true
        StringBuilder sb = new StringBuilder("test");
        StringBuffer sbuf = new StringBuffer("test");
        assertTrue(StringUtilities.equals(sb, sbuf));

        // different lengths -> false
        assertFalse(StringUtilities.equals("abc", "abcd"));

        // same length but different character -> false
        assertFalse(StringUtilities.equals("abc", "abx"));

        // custom CharSequence implementation -> true when content matches
        CharSequence custom = new CharSequence() {
            private final String data = "custom";

            @Override public int length() { return data.length(); }

            @Override public char charAt(int index) { return data.charAt(index); }

            @Override public CharSequence subSequence(int start, int end) { return data.subSequence(start, end); }

            @Override public String toString() { return data; }
        };
        assertTrue(StringUtilities.equals(custom, "custom"));
        // same custom instance compared to itself -> true
        assertTrue(StringUtilities.equals(custom, custom));
    }
}
