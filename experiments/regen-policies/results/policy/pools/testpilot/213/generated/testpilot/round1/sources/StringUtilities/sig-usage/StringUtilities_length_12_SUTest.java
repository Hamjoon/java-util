package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_length_12_SUTest {

    @Test
    public void testLength() {
        // null CharSequence should be treated as length 0
        assertEquals("null should yield length 0", 0, StringUtilities.length((CharSequence) null));

        // Empty String
        assertEquals("empty string should yield length 0", 0, StringUtilities.length(""));

        // Non‑empty String
        assertEquals("hello should have length 5", 5, StringUtilities.length("hello"));

        // StringBuilder (implements CharSequence)
        StringBuilder sb = new StringBuilder("world");
        assertEquals("StringBuilder 'world' should have length 5", 5, StringUtilities.length(sb));

        // Custom CharSequence implementation
        CharSequence custom = new CharSequence() {
            private final char[] data = {'a', 'b', 'c', 'd'};
            @Override public int length() { return data.length; }
            @Override public char charAt(int index) { return data[index]; }
            @Override public CharSequence subSequence(int start, int end) { return new String(data, start, end - start); }
            @Override public String toString() { return new String(data); }
        };
        assertEquals("custom CharSequence should report length 4", 4, StringUtilities.length(custom));
    }
}
