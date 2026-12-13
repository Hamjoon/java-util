package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsIgnoreCase_3_SDTest {

    @Test
    public void testEqualsIgnoreCase() {
        // both null -> true
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));

        // one null, one non‑null -> false
        assertFalse(StringUtilities.equalsIgnoreCase(null, "abc"));
        assertFalse(StringUtilities.equalsIgnoreCase("abc", null));

        // identical strings, same case -> true
        assertTrue(StringUtilities.equalsIgnoreCase("HelloWorld", "HelloWorld"));

        // identical strings, different case -> true
        assertTrue(StringUtilities.equalsIgnoreCase("HelloWorld", "helloworld"));
        assertTrue(StringUtilities.equalsIgnoreCase("HeLLo", "hElLo"));

        // different strings, same length -> false
        assertFalse(StringUtilities.equalsIgnoreCase("Hello", "World"));

        // different strings, different length -> false
        assertFalse(StringUtilities.equalsIgnoreCase("Hello", "HelloWorld"));

        // CharSequence implementations other than String
        StringBuilder sb1 = new StringBuilder("TestCase");
        StringBuilder sb2 = new StringBuilder("testcase");
        assertTrue(StringUtilities.equalsIgnoreCase(sb1, sb2));

        // Mixed CharSequence types
        CharSequence cs1 = "MiXeD";
        CharSequence cs2 = new StringBuilder("mixed");
        assertTrue(StringUtilities.equalsIgnoreCase(cs1, cs2));

        // Custom CharSequence implementation
        CharSequence custom = new CharSequence() {
            private final String data = "CuStOm";
            @Override public int length() { return data.length(); }
            @Override public char charAt(int index) { return data.charAt(index); }
            @Override public CharSequence subSequence(int start, int end) { return data.subSequence(start, end); }
            @Override public String toString() { return data; }
        };
        assertTrue(StringUtilities.equalsIgnoreCase(custom, "custom"));
        assertFalse(StringUtilities.equalsIgnoreCase(custom, "different"));
    }
}
