package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StringUtilities_isEmpty_8_SDTest {

    @Test
    public void testIsEmpty() {
        // null should be considered empty
        assertTrue("null should be empty", StringUtilities.isEmpty(null));

        // empty string should be considered empty
        assertTrue("empty string should be empty", StringUtilities.isEmpty(""));

        // whitespace only strings should be considered empty
        assertTrue("single space should be empty", StringUtilities.isEmpty(" "));
        assertTrue("multiple spaces should be empty", StringUtilities.isEmpty("   "));
        assertTrue("tab and newline should be empty", StringUtilities.isEmpty("\t\n\r"));

        // non‑empty strings should not be considered empty
        assertFalse("non‑empty string should not be empty", StringUtilities.isEmpty("a"));
        assertFalse("string with leading whitespace should not be empty", StringUtilities.isEmpty("  a"));
        assertFalse("string with trailing whitespace should not be empty", StringUtilities.isEmpty("a  "));

        // CharSequence implementations other than String
        StringBuilder sbEmpty = new StringBuilder();
        assertTrue("StringBuilder empty should be empty", StringUtilities.isEmpty(sbEmpty));

        StringBuilder sbWhitespace = new StringBuilder("   ");
        assertTrue("StringBuilder whitespace should be empty", StringUtilities.isEmpty(sbWhitespace));

        StringBuilder sbNonEmpty = new StringBuilder("foo");
        assertFalse("StringBuilder non‑empty should not be empty", StringUtilities.isEmpty(sbNonEmpty));

        // Custom CharSequence implementation
        CharSequence customEmpty = new CharSequence() {
            public int length() { return 0; }
            public char charAt(int index) { throw new IndexOutOfBoundsException(); }
            public CharSequence subSequence(int start, int end) { return this; }
            public String toString() { return ""; }
        };
        assertTrue("custom empty CharSequence should be empty", StringUtilities.isEmpty(customEmpty));

        CharSequence customWhitespace = new CharSequence() {
            public int length() { return 3; }
            public char charAt(int index) { return ' '; }
            public CharSequence subSequence(int start, int end) { return this; }
            public String toString() { return "   "; }
        };
        assertTrue("custom whitespace CharSequence should be empty", StringUtilities.isEmpty(customWhitespace));

        CharSequence customNonEmpty = new CharSequence() {
            public int length() { return 2; }
            public char charAt(int index) { return index == 0 ? 'x' : 'y'; }
            public CharSequence subSequence(int start, int end) { return this; }
            public String toString() { return "xy"; }
        };
        assertFalse("custom non‑empty CharSequence should not be empty", StringUtilities.isEmpty(customNonEmpty));
    }
}
