package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsIgnoreCase_3_SBTest {

    @Test
    public void testEqualsIgnoreCase() {
        // Same reference (including both null) should be true
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));
        String same = "TestString";
        assertTrue(StringUtilities.equalsIgnoreCase(same, same));

        // One null, one non‑null should be false
        assertFalse(StringUtilities.equalsIgnoreCase(null, "abc"));
        assertFalse(StringUtilities.equalsIgnoreCase("abc", null));

        // Different lengths should be false
        assertFalse(StringUtilities.equalsIgnoreCase("abc", "abcd"));
        assertFalse(StringUtilities.equalsIgnoreCase(new StringBuilder("abc"), new StringBuilder("ab")));

        // Same characters, same case
        assertTrue(StringUtilities.equalsIgnoreCase("HelloWorld", "HelloWorld"));
        assertTrue(StringUtilities.equalsIgnoreCase(new StringBuilder("HelloWorld"), "HelloWorld"));
        assertTrue(StringUtilities.equalsIgnoreCase("HelloWorld", new StringBuffer("HelloWorld")));

        // Same characters, different case
        assertTrue(StringUtilities.equalsIgnoreCase("HelloWorld", "helloworld"));
        assertTrue(StringUtilities.equalsIgnoreCase("HELLOWORLD", "helloworld"));
        assertTrue(StringUtilities.equalsIgnoreCase(new StringBuilder("HeLLoWoRLd"), new StringBuffer("hElLoWoRlD")));

        // Same length but different characters
        assertFalse(StringUtilities.equalsIgnoreCase("HelloWorld", "HelloWorle"));
        assertFalse(StringUtilities.equalsIgnoreCase(new StringBuilder("abcd"), new StringBuffer("abcf")));

        // Verify that a custom CharSequence implementation works
        CharSequence custom1 = new CharSequence() {
            private final String data = "CustomSeq";
            public int length() { return data.length(); }
            public char charAt(int index) { return data.charAt(index); }
            public CharSequence subSequence(int start, int end) { return data.subSequence(start, end); }
            public String toString() { return data; }
        };
        CharSequence custom2 = new CharSequence() {
            private final String data = "customseq";
            public int length() { return data.length(); }
            public char charAt(int index) { return data.charAt(index); }
            public CharSequence subSequence(int start, int end) { return data.subSequence(start, end); }
            public String toString() { return data; }
        };
        assertTrue(StringUtilities.equalsIgnoreCase(custom1, custom2));
    }
}
