package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_equalsIgnoreCase_3_SBTest {

    @Test
    public void testEqualsIgnoreCase() {
        // Same reference (including same object)
        CharSequence same = "HelloWorld";
        assertTrue(StringUtilities.equalsIgnoreCase(same, same));

        // Both null should be considered equal
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));

        // One null, one non‑null
        assertFalse(StringUtilities.equalsIgnoreCase(null, "test"));
        assertFalse(StringUtilities.equalsIgnoreCase("test", null));

        // Different lengths
        assertFalse(StringUtilities.equalsIgnoreCase("abc", "ab"));

        // Case‑insensitive equality for plain strings
        assertTrue(StringUtilities.equalsIgnoreCase("AbCdeF", "aBcDeF"));

        // Mismatch
        assertFalse(StringUtilities.equalsIgnoreCase("Hello", "World"));

        // Using other CharSequence implementations (StringBuilder)
        StringBuilder sb1 = new StringBuilder("MiXeD");
        StringBuilder sb2 = new StringBuilder("mixed");
        assertTrue(StringUtilities.equalsIgnoreCase(sb1, sb2));

        // Custom CharSequence implementations
        CharSequence custom1 = new CharSequence() {
            public int length() { return 3; }
            public char charAt(int index) { return "AbC".charAt(index); }
            public CharSequence subSequence(int start, int end) { return "AbC".subSequence(start, end); }
            public String toString() { return "AbC"; }
        };
        CharSequence custom2 = new CharSequence() {
            public int length() { return 3; }
            public char charAt(int index) { return "aBc".charAt(index); }
            public CharSequence subSequence(int start, int end) { return "aBc".subSequence(start, end); }
            public String toString() { return "aBc"; }
        };
        assertTrue(StringUtilities.equalsIgnoreCase(custom1, custom2));
    }
}
