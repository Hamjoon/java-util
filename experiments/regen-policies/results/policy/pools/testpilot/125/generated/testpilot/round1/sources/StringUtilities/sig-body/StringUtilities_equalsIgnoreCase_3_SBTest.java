package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_equalsIgnoreCase_3_SBTest {

    @Test
    public void testEqualsIgnoreCase() {
        // both null -> true (same reference)
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));

        // one null, one non‑null -> false
        assertFalse(StringUtilities.equalsIgnoreCase("abc", null));
        assertFalse(StringUtilities.equalsIgnoreCase(null, "abc"));

        // same object reference -> true
        String same = "SameString";
        assertTrue(StringUtilities.equalsIgnoreCase(same, same));

        // equal strings, same case -> true
        assertTrue(StringUtilities.equalsIgnoreCase("JUnit", "JUnit"));

        // equal strings, different case -> true
        assertTrue(StringUtilities.equalsIgnoreCase("JUnit", "junit"));
        assertTrue(StringUtilities.equalsIgnoreCase("TeStInG", "testing"));

        // different lengths -> false
        assertFalse(StringUtilities.equalsIgnoreCase("short", "longer"));

        // different content, same length -> false
        assertFalse(StringUtilities.equalsIgnoreCase("abcde", "abCdf"));

        // CharSequence implementations other than String
        StringBuilder sb = new StringBuilder("MiXeD");
        assertTrue(StringUtilities.equalsIgnoreCase(sb, "mixed"));
        assertTrue(StringUtilities.equalsIgnoreCase("MIXED", sb));

        // Using a custom CharSequence
        CharSequence custom = new CharSequence() {
            private final String data = "CuStOm";
            @Override public int length() { return data.length(); }
            @Override public char charAt(int index) { return data.charAt(index); }
            @Override public CharSequence subSequence(int start, int end) { return data.subSequence(start, end); }
            @Override public String toString() { return data; }
        };
        assertTrue(StringUtilities.equalsIgnoreCase(custom, "custom"));
        assertTrue(StringUtilities.equalsIgnoreCase("CUSTOM", custom));
    }
}
