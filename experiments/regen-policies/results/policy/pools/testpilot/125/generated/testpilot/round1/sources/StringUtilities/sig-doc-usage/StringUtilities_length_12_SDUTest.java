package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_length_12_SDUTest {

    @Test
    public void testLength() {
        // null input should return 0
        assertEquals("Length of null should be 0", 0, StringUtilities.length(null));

        // empty CharSequence
        assertEquals("Length of empty string should be 0", 0, StringUtilities.length(""));

        // regular String
        assertEquals("Length of \"abc\" should be 3", 3, StringUtilities.length("abc"));

        // StringBuilder (implements CharSequence)
        StringBuilder sb = new StringBuilder("hello");
        assertEquals("Length of StringBuilder \"hello\" should be 5", 5, StringUtilities.length(sb));

        // custom CharSequence implementation
        CharSequence custom = new CharSequence() {
            private final char[] data = {'J', 'U', 'N', 'I', 'T'};
            @Override public int length() { return data.length; }
            @Override public char charAt(int index) { return data[index]; }
            @Override public CharSequence subSequence(int start, int end) { return new String(data, start, end - start); }
            @Override public String toString() { return new String(data); }
        };
        assertEquals("Length of custom CharSequence should be 5", 5, StringUtilities.length(custom));
    }
}
