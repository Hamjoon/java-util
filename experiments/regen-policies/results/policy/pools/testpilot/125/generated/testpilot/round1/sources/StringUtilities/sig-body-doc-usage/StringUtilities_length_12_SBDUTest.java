package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringUtilities_length_12_SBDUTest {

    @Test
    public void testLength() {
        // null input should yield 0
        assertEquals(0, StringUtilities.length(null));

        // empty CharSequence
        assertEquals(0, StringUtilities.length(""));

        // regular String
        assertEquals(5, StringUtilities.length("hello"));

        // StringBuilder (implements CharSequence)
        StringBuilder sb = new StringBuilder("world");
        assertEquals(5, StringUtilities.length(sb));

        // Anonymous CharSequence implementation
        CharSequence anon = new CharSequence() {
            @Override public int length() { return 3; }
            @Override public char charAt(int index) { return "abc".charAt(index); }
            @Override public CharSequence subSequence(int start, int end) { return "abc".subSequence(start, end); }
            @Override public String toString() { return "abc"; }
        };
        assertEquals(3, StringUtilities.length(anon));

        // Mockito mock to ensure the method delegates to cs.length()
        CharSequence mock = Mockito.mock(CharSequence.class);
        Mockito.when(mock.length()).thenReturn(7);
        assertEquals(7, StringUtilities.length(mock));
        Mockito.verify(mock).length();
    }
}
