package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_length_12_SUTest {

    @Test
    public void testLength() {
        // null input should return 0
        assertEquals("Length of null should be 0", 0, StringUtilities.length(null));

        // empty CharSequence (String) should return 0
        assertEquals("Length of empty string should be 0", 0, StringUtilities.length(""));

        // regular String
        String hello = "Hello, world!";
        assertEquals("Length of a normal string", hello.length(), StringUtilities.length(hello));

        // StringBuilder (implements CharSequence)
        StringBuilder sb = new StringBuilder("StringBuilder");
        assertEquals("Length of StringBuilder", sb.length(), StringUtilities.length(sb));

        // Custom CharSequence implementation
        CharSequence custom = new CharSequence() {
            private final char[] data = {'a', 'b', 'c', 'd'};
            @Override public int length() { return data.length; }
            @Override public char charAt(int index) { return data[index]; }
            @Override public CharSequence subSequence(int start, int end) { return new String(data, start, end - start); }
            @Override public String toString() { return new String(data); }
        };
        assertEquals("Length of custom CharSequence", custom.length(), StringUtilities.length(custom));

        // Verify that length does not modify the CharSequence (immutability test)
        String mutable = new StringBuilder("mutable").toString(); // plain String, immutable
        int lenBefore = StringUtilities.length(mutable);
        assertEquals("Length should be consistent across calls", lenBefore, StringUtilities.length(mutable));
    }
}
