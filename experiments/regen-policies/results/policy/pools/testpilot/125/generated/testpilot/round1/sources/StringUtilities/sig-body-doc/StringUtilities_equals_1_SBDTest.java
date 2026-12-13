package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_equals_1_SBDTest {

    @Test
    public void testEquals() {
        // both null → true
        assertTrue(StringUtilities.equals(null, null));

        // one null → false
        assertFalse(StringUtilities.equals(null, "abc"));
        assertFalse(StringUtilities.equals(new StringBuilder("abc"), null));

        // equal String instances (case‑sensitive)
        assertTrue(StringUtilities.equals("hello", "hello"));
        assertFalse(StringUtilities.equals("Hello", "hello"));

        // equal content but different concrete CharSequence types
        StringBuilder sb = new StringBuilder("world");
        StringBuffer sbuf = new StringBuffer("world");
        assertTrue(StringUtilities.equals(sb, sbuf));

        // different lengths → false
        assertFalse(StringUtilities.equals("short", "longer"));

        // same length, different characters → false
        assertFalse(StringUtilities.equals("abcd", "abce"));

        // custom CharSequence implementation
        CharSequence custom = new CharSequence() {
            private final char[] data = {'x', 'y', 'z'};
            @Override public int length() { return data.length; }
            @Override public char charAt(int index) { return data[index]; }
            @Override public CharSequence subSequence(int start, int end) { return new String(data, start, end - start); }
            @Override public String toString() { return new String(data); }
        };
        assertTrue(StringUtilities.equals(custom, "xyz"));
        assertFalse(StringUtilities.equals(custom, "xyZ"));

        // Mockito‑mocked CharSequence that pretends to be equal
        CharSequence mock1 = Mockito.mock(CharSequence.class);
        CharSequence mock2 = Mockito.mock(CharSequence.class);
        Mockito.when(mock1.length()).thenReturn(3);
        Mockito.when(mock2.length()).thenReturn(3);
        Mockito.when(mock1.charAt(Mockito.anyInt())).thenAnswer(invocation -> {
            int i = invocation.getArgument(0);
            return "abc".charAt(i);
        });
        Mockito.when(mock2.charAt(Mockito.anyInt())).thenAnswer(invocation -> {
            int i = invocation.getArgument(0);
            return "abc".charAt(i);
        });
        assertTrue(StringUtilities.equals(mock1, mock2));

        // verify that the implementation actually iterated over each character
        Mockito.verify(mock1, Mockito.times(3)).charAt(Mockito.anyInt());
        Mockito.verify(mock2, Mockito.times(3)).charAt(Mockito.anyInt());
    }
}
