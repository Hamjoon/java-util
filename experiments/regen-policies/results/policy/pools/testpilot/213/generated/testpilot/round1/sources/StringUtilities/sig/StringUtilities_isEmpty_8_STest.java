package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_isEmpty_8_STest {

    @Test
    public void testIsEmpty() {
        // Null should be considered empty
        assertTrue("null CharSequence should be empty", StringUtilities.isEmpty(null));

        // Empty String
        assertTrue("Empty string should be empty", StringUtilities.isEmpty(""));

        // Empty StringBuilder (implements CharSequence)
        assertTrue("Empty StringBuilder should be empty", StringUtilities.isEmpty(new StringBuilder()));

        // Empty CharSequence implementation via anonymous class
        CharSequence emptySeq = new CharSequence() {
            public int length() { return 0; }
            public char charAt(int index) { throw new IndexOutOfBoundsException(); }
            public CharSequence subSequence(int start, int end) { return this; }
            public String toString() { return ""; }
        };
        assertTrue("Custom empty CharSequence should be empty", StringUtilities.isEmpty(emptySeq));

        // Non‑empty String
        assertFalse("Non‑empty string should not be empty", StringUtilities.isEmpty("test"));

        // Non‑empty StringBuilder
        assertFalse("Non‑empty StringBuilder should not be empty", StringUtilities.isEmpty(new StringBuilder("data")));

        // Non‑empty CharSequence implementation via anonymous class
        CharSequence nonEmptySeq = new CharSequence() {
            public int length() { return 3; }
            public char charAt(int index) { return "abc".charAt(index); }
            public CharSequence subSequence(int start, int end) { return "abc".subSequence(start, end); }
            public String toString() { return "abc"; }
        };
        assertFalse("Custom non‑empty CharSequence should not be empty", StringUtilities.isEmpty(nonEmptySeq));
    }
}
