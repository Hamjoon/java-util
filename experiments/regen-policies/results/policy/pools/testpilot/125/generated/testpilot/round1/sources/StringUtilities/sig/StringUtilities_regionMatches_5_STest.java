package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_regionMatches_5_STest {

    @Test
    public void testRegionMatches() {
        // exact match, case‑sensitive
        assertTrue(StringUtilities.regionMatches("HelloWorld", false, 0,
                "Hello", 0, 5));

        // mismatch because of case when case‑sensitive
        assertFalse(StringUtilities.regionMatches("HelloWorld", false, 0,
                "hello", 0, 5));

        // same characters but ignore case → should match
        assertTrue(StringUtilities.regionMatches("HelloWorld", true, 0,
                "hello", 0, 5));

        // match a region that starts in the middle of the source string
        assertTrue(StringUtilities.regionMatches("HelloWorld", false, 5,
                "World", 0, 5));

        // zero‑length region is always considered a match
        assertTrue(StringUtilities.regionMatches("Anything", false, 3,
                "Whatever", 2, 0));

        // source CharSequence is a StringBuilder, ignore case
        StringBuilder sb = new StringBuilder("AbCdEf");
        assertTrue(StringUtilities.regionMatches(sb, true, 2,
                "cde", 0, 3));

        // source CharSequence is an anonymous implementation
        CharSequence custom = new CharSequence() {
            private final String data = "Test";
            @Override public int length() { return data.length(); }
            @Override public char charAt(int index) { return data.charAt(index); }
            @Override public CharSequence subSequence(int start, int end) { return data.subSequence(start, end); }
            @Override public String toString() { return data; }
        };
        assertTrue(StringUtilities.regionMatches("MyTestString", false, 2,
                custom, 0, 4));
    }
}
