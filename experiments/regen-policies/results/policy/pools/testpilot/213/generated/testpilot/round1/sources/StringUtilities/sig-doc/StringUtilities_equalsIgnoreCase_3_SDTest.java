package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_equalsIgnoreCase_3_SDTest {

    @Test
    public void testEqualsIgnoreCase() {
        // Both arguments null → true
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));

        // One argument null → false
        assertFalse(StringUtilities.equalsIgnoreCase(null, "abc"));
        assertFalse(StringUtilities.equalsIgnoreCase("abc", null));

        // Same case strings → true
        assertTrue(StringUtilities.equalsIgnoreCase("Hello", "Hello"));

        // Different case strings → true
        assertTrue(StringUtilities.equalsIgnoreCase("Hello", "hELLo"));
        assertTrue(StringUtilities.equalsIgnoreCase("HELLO", "hello"));

        // Different content or length → false
        assertFalse(StringUtilities.equalsIgnoreCase("Hello", "World"));
        assertFalse(StringUtilities.equalsIgnoreCase("Hello", "Helloo"));
        assertFalse(StringUtilities.equalsIgnoreCase("Hello", "Hell"));

        // Different CharSequence implementations (StringBuilder vs StringBuffer) → true
        StringBuilder sb1 = new StringBuilder("TestCase");
        StringBuffer sb2 = new StringBuffer("testcase");
        assertTrue(StringUtilities.equalsIgnoreCase(sb1, sb2));

        // Custom CharSequence implementation → true/false
        CharSequence custom = new CharSequence() {
            private final String data = "MiXeD";
            @Override public int length() { return data.length(); }
            @Override public char charAt(int index) { return data.charAt(index); }
            @Override public CharSequence subSequence(int start, int end) { return data.subSequence(start, end); }
            @Override public String toString() { return data; }
        };
        assertTrue(StringUtilities.equalsIgnoreCase(custom, "mixed"));
        assertFalse(StringUtilities.equalsIgnoreCase(custom, "mixer"));
    }
}
