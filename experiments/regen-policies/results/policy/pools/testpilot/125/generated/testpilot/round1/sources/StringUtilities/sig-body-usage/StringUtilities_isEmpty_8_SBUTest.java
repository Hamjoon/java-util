package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_isEmpty_8_SBUTest {

    @Test
    public void testIsEmpty() {
        // null should be considered empty
        assertTrue("null CharSequence should be empty", StringUtilities.isEmpty(null));

        // Empty string
        assertTrue("Empty string should be empty", StringUtilities.isEmpty(""));

        // Whitespace-only strings
        assertTrue("String with spaces should be empty", StringUtilities.isEmpty("   "));
        assertTrue("String with tabs and newlines should be empty", StringUtilities.isEmpty("\t\n\r"));

        // Non‑empty strings
        assertFalse("String with a non‑whitespace character should not be empty", StringUtilities.isEmpty("a"));
        assertFalse("String with leading whitespace but a character should not be empty", StringUtilities.isEmpty(" a"));
        assertFalse("String with trailing whitespace but a character should not be empty", StringUtilities.isEmpty("a "));

        // CharSequence implementations other than String
        StringBuilder sbEmpty = new StringBuilder();
        assertTrue("Empty StringBuilder should be empty", StringUtilities.isEmpty(sbEmpty));

        StringBuilder sbWhitespace = new StringBuilder(" \t");
        assertTrue("Whitespace‑only StringBuilder should be empty", StringUtilities.isEmpty(sbWhitespace));

        StringBuilder sbNonEmpty = new StringBuilder("test");
        assertFalse("Non‑empty StringBuilder should not be empty", StringUtilities.isEmpty(sbNonEmpty));

        // Custom CharSequence
        CharSequence customEmpty = new CharSequence() {
            public int length() { return 0; }
            public char charAt(int index) { throw new IndexOutOfBoundsException(); }
            public CharSequence subSequence(int start, int end) { return this; }
            public String toString() { return ""; }
        };
        assertTrue("Custom empty CharSequence should be empty", StringUtilities.isEmpty(customEmpty));

        CharSequence customWhitespace = new CharSequence() {
            public int length() { return 2; }
            public char charAt(int index) { return index == 0 ? ' ' : '\n'; }
            public CharSequence subSequence(int start, int end) { return this; }
            public String toString() { return " \n"; }
        };
        assertTrue("Custom whitespace CharSequence should be empty", StringUtilities.isEmpty(customWhitespace));

        CharSequence customNonEmpty = new CharSequence() {
            public int length() { return 3; }
            public char charAt(int index) { return index == 0 ? 'x' : ' '; }
            public CharSequence subSequence(int start, int end) { return this; }
            public String toString() { return "x  "; }
        };
        assertFalse("Custom non‑empty CharSequence should not be empty", StringUtilities.isEmpty(customNonEmpty));
    }
}
