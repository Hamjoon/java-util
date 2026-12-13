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
        assertEquals("null CharSequence should return 0", 0, StringUtilities.length(null));

        // empty CharSequence
        assertEquals("empty String should return 0", 0, StringUtilities.length(""));

        // regular String
        assertEquals("String \"abc\" should return 3", 3, StringUtilities.length("abc"));

        // StringBuilder (implements CharSequence)
        StringBuilder sb = new StringBuilder("hello");
        assertEquals("StringBuilder \"hello\" should return 5", 5, StringUtilities.length(sb));

        // Custom CharSequence implementation
        CharSequence custom = new CharSequence() {
            private final char[] data = {'x', 'y', 'z', '1', '2', '3', '4'};
            @Override public int length() { return data.length; }
            @Override public char charAt(int index) { return data[index]; }
            @Override public CharSequence subSequence(int start, int end) { return new String(data, start, end - start); }
            @Override public String toString() { return new String(data); }
        };
        assertEquals("Custom CharSequence of length 7 should return 7", 7, StringUtilities.length(custom));

        // Unicode surrogate pair (emoji) – length counts UTF‑16 code units
        String emoji = "😀"; // U+1F600, represented by two UTF‑16 code units
        assertEquals("Emoji string should have length 2 (UTF‑16 code units)", 2, StringUtilities.length(emoji));
    }
}
