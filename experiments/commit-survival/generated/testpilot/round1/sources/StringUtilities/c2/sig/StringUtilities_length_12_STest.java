package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link StringUtilities#length(CharSequence)}.
 */
public class StringUtilities_length_12_STest {

    @Test
    public void testLength() {
        // null should be treated as length 0
        assertEquals("null CharSequence should have length 0", 0, StringUtilities.length(null));

        // empty CharSequence
        assertEquals("empty String should have length 0", 0, StringUtilities.length(""));
        assertEquals("empty StringBuilder should have length 0", 0, StringUtilities.length(new StringBuilder()));

        // regular String
        String str = "Hello, World!";
        assertEquals("String length should match String.length()", str.length(),
                StringUtilities.length(str));

        // StringBuilder
        StringBuilder sb = new StringBuilder("StringBuilder test");
        assertEquals("StringBuilder length should match its length()", sb.length(),
                StringUtilities.length(sb));

        // custom CharSequence implementation
        CharSequence custom = new CharSequence() {
            private final char[] data = {'a', 'b', 'c', 'd'};
            @Override public int length() { return data.length; }
            @Override public char charAt(int index) { return data[index]; }
            @Override public CharSequence subSequence(int start, int end) { return new String(data, start, end - start); }
            @Override public String toString() { return new String(data); }
        };
        assertEquals("Custom CharSequence length should be reported correctly", 4,
                StringUtilities.length(custom));
    }
}
