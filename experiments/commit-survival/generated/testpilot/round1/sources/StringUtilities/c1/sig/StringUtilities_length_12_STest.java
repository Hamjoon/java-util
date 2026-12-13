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
        assertEquals(0, StringUtilities.length(null));

        // empty CharSequence
        assertEquals(0, StringUtilities.length(""));

        // regular String
        assertEquals(5, StringUtilities.length("Hello"));

        // StringBuilder (implements CharSequence)
        StringBuilder sb = new StringBuilder("Builder");
        assertEquals(7, StringUtilities.length(sb));

        // Custom CharSequence implementation
        CharSequence custom = new CharSequence() {
            private final char[] data = {'a', 'b', 'c', 'd'};
            @Override public int length() { return data.length; }
            @Override public char charAt(int index) { return data[index]; }
            @Override public CharSequence subSequence(int start, int end) { return new String(data, start, end - start); }
            @Override public String toString() { return new String(data); }
        };
        assertEquals(4, StringUtilities.length(custom));

        // Unicode surrogate pair – length should count code units, not code points
        String surrogate = "\uD83D\uDE00"; // 😀 (two char code units)
        assertEquals(2, StringUtilities.length(surrogate));
    }
}
