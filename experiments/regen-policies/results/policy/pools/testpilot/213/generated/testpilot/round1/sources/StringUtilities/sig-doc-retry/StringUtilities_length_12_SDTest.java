package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.nio.CharBuffer;

/**
 * Tests for {@link StringUtilities#length(CharSequence)}.
 */
public class StringUtilities_length_12_SDTest {

    @Test
    public void testLength() {
        // Null input should yield 0
        assertEquals(0, StringUtilities.length(null));

        // Empty CharSequence
        assertEquals(0, StringUtilities.length(""));

        // Regular String
        assertEquals(5, StringUtilities.length("Hello"));

        // StringBuilder (implements CharSequence)
        StringBuilder sb = new StringBuilder("World");
        assertEquals(5, StringUtilities.length(sb));

        // Anonymous CharSequence implementation
        CharSequence custom = new CharSequence() {
            private final String data = "CustomSeq";
            @Override public int length() { return data.length(); }
            @Override public char charAt(int index) { return data.charAt(index); }
            @Override public CharSequence subSequence(int start, int end) { return data.subSequence(start, end); }
            @Override public String toString() { return data; }
        };
        // "CustomSeq" has 9 characters, not 10
        assertEquals(9, StringUtilities.length(custom));

        // CharBuffer (also a CharSequence)
        CharBuffer buffer = CharBuffer.wrap("Buffer");
        assertEquals(6, StringUtilities.length(buffer));
    }
}
