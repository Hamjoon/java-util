package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_length_12_SBTest {

    @Test
    public void testLength() {
        // Null CharSequence should be treated as length 0
        assertEquals(0, StringUtilities.length(null));

        // Empty string
        assertEquals(0, StringUtilities.length(""));

        // Regular String
        assertEquals(3, StringUtilities.length("abc"));

        // StringBuilder (implements CharSequence)
        assertEquals(5, StringUtilities.length(new StringBuilder("hello")));

        // Custom CharSequence implementation
        CharSequence custom = new CharSequence() {
            @Override public int length() { return 7; }
            @Override public char charAt(int index) { return "custom".charAt(index); }
            @Override public CharSequence subSequence(int start, int end) { return "custom".subSequence(start, end); }
            @Override public String toString() { return "custom"; }
        };
        assertEquals(7, StringUtilities.length(custom));
    }
}
