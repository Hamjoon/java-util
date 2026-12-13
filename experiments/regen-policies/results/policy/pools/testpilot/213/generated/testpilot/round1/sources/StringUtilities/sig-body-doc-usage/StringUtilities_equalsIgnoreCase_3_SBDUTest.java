package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsIgnoreCase_3_SBDUTest {

    @Test
    public void testEqualsIgnoreCase() {
        // both null -> true
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));

        // one null -> false
        assertFalse(StringUtilities.equalsIgnoreCase(null, "test"));
        assertFalse(StringUtilities.equalsIgnoreCase("test", null));

        // same reference -> true (even if content differs, but we use same object)
        StringBuilder sameRef = new StringBuilder("MiXeD");
        assertTrue(StringUtilities.equalsIgnoreCase(sameRef, sameRef));

        // different lengths -> false
        assertFalse(StringUtilities.equalsIgnoreCase("abc", "ab"));
        assertFalse(StringUtilities.equalsIgnoreCase(new StringBuilder("abcd"), "abc"));

        // case‑insensitive equality with plain Strings
        assertTrue(StringUtilities.equalsIgnoreCase("TeSt", "test"));
        assertTrue(StringUtilities.equalsIgnoreCase("TEST", "test"));
        assertTrue(StringUtilities.equalsIgnoreCase("test", "TEST"));

        // case‑insensitive equality with mixed CharSequence types
        assertTrue(StringUtilities.equalsIgnoreCase(new StringBuilder("TeSt"), "test"));
        assertTrue(StringUtilities.equalsIgnoreCase("TeSt", new StringBuffer("test")));
        assertTrue(StringUtilities.equalsIgnoreCase(new StringBuilder("TeSt"), new StringBuffer("TEST")));

        // false when content differs despite same length
        assertFalse(StringUtilities.equalsIgnoreCase("test", "tost"));
        assertFalse(StringUtilities.equalsIgnoreCase(new StringBuilder("test"), new StringBuffer("tost")));

        // verify that the method works with a custom CharSequence implementation
        CharSequence custom = new CharSequence() {
            private final String data = "CaSeInSeNsItIvE";
            @Override public int length() { return data.length(); }
            @Override public char charAt(int index) { return data.charAt(index); }
            @Override public CharSequence subSequence(int start, int end) { return data.subSequence(start, end); }
            @Override public String toString() { return data; }
        };
        assertTrue(StringUtilities.equalsIgnoreCase(custom, "caseinsensitive"));
        assertFalse(StringUtilities.equalsIgnoreCase(custom, "different"));
    }
}
