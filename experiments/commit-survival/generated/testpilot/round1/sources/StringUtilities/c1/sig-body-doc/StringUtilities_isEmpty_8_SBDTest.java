package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link StringUtilities#isEmpty(CharSequence)}.
 */
public class StringUtilities_isEmpty_8_SBDTest {

    @Test
    public void testIsEmpty() {
        // null should be considered empty
        assertTrue("null should be empty", StringUtilities.isEmpty(null));

        // empty string
        assertTrue("empty string should be empty", StringUtilities.isEmpty(""));

        // whitespace only strings
        assertTrue("space only should be empty", StringUtilities.isEmpty("   "));
        assertTrue("tab only should be empty", StringUtilities.isEmpty("\t"));
        assertTrue("newline only should be empty", StringUtilities.isEmpty("\n"));
        assertTrue("mixed whitespace should be empty", StringUtilities.isEmpty(" \t\n\r "));

        // non‑empty strings
        assertFalse("non‑empty string should not be empty", StringUtilities.isEmpty("a"));
        assertFalse("string with leading whitespace but content should not be empty", StringUtilities.isEmpty(" a"));
        assertFalse("string with trailing whitespace but content should not be empty", StringUtilities.isEmpty("a "));
        assertFalse("string with internal whitespace but content should not be empty", StringUtilities.isEmpty("a b"));

        // CharSequence implementations other than String
        StringBuilder sbEmpty = new StringBuilder();
        assertTrue("StringBuilder empty should be empty", StringUtilities.isEmpty(sbEmpty));

        StringBuilder sbWhitespace = new StringBuilder("   \t");
        assertTrue("StringBuilder whitespace only should be empty", StringUtilities.isEmpty(sbWhitespace));

        StringBuilder sbContent = new StringBuilder("hello");
        assertFalse("StringBuilder with content should not be empty", StringUtilities.isEmpty(sbContent));

        // Custom CharSequence
        CharSequence customEmpty = new CharSequence() {
            public int length() { return 0; }
            public char charAt(int index) { throw new IndexOutOfBoundsException(); }
            public CharSequence subSequence(int start, int end) { return this; }
            public String toString() { return ""; }
        };
        assertTrue("Custom empty CharSequence should be empty", StringUtilities.isEmpty(customEmpty));

        CharSequence customWhitespace = new CharSequence() {
            private final String data = " \n\r";
            public int length() { return data.length(); }
            public char charAt(int index) { return data.charAt(index); }
            public CharSequence subSequence(int start, int end) { return data.subSequence(start, end); }
            public String toString() { return data; }
        };
        assertTrue("Custom whitespace CharSequence should be empty", StringUtilities.isEmpty(customWhitespace));

        CharSequence customContent = new CharSequence() {
            private final String data = "x y";
            public int length() { return data.length(); }
            public char charAt(int index) { return data.charAt(index); }
            public CharSequence subSequence(int start, int end) { return data.subSequence(start, end); }
            public String toString() { return data; }
        };
        assertFalse("Custom non‑empty CharSequence should not be empty", StringUtilities.isEmpty(customContent));
    }
}
