package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_length_12_SBDUTest {

    @Test
    public void testLength() {
        // null CharSequence should return 0
        assertEquals(0, StringUtilities.length((CharSequence) null));

        // Empty String should return 0
        assertEquals(0, StringUtilities.length(""));

        // Regular non‑empty String
        assertEquals(3, StringUtilities.length("abc"));

        // StringBuilder implements CharSequence
        StringBuilder sb = new StringBuilder("hello");
        assertEquals(5, StringUtilities.length(sb));

        // Custom CharSequence implementation
        CharSequence custom = new CharSequence() {
            private final char[] data = {'J', 'a', 'v', 'a'};
            @Override public int length() { return data.length; }
            @Override public char charAt(int index) { return data[index]; }
            @Override public CharSequence subSequence(int start, int end) {
                return new String(data, start, end - start);
            }
            @Override public String toString() { return new String(data); }
        };
        assertEquals(4, StringUtilities.length(custom));
    }
}
