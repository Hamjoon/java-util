package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_length_12_SBDTest {

    @Test
    public void testLength() {
        // null input should return 0
        assertEquals(0, StringUtilities.length(null));

        // empty CharSequence (String) should return 0
        assertEquals(0, StringUtilities.length(""));

        // regular String
        String hello = "Hello, world!";
        assertEquals(hello.length(), StringUtilities.length(hello));

        // StringBuilder (implements CharSequence)
        StringBuilder sb = new StringBuilder("builder");
        assertEquals(sb.length(), StringUtilities.length(sb));

        // custom CharSequence implementation
        CharSequence custom = new CharSequence() {
            private final char[] data = {'a', 'b', 'c', 'd'};
            @Override public int length() { return data.length; }
            @Override public char charAt(int index) { return data[index]; }
            @Override public CharSequence subSequence(int start, int end) { return new String(data, start, end - start); }
            @Override public String toString() { return new String(data); }
        };
        assertEquals(custom.length(), StringUtilities.length(custom));

        // Mockito mock of CharSequence
        CharSequence mock = Mockito.mock(CharSequence.class);
        Mockito.when(mock.length()).thenReturn(42);
        assertEquals(42, StringUtilities.length(mock));
        // verify that length() was indeed called
        Mockito.verify(mock).length();

        // Hamcrest style assertion for a non‑null CharSequence
        assertThat("Length of 'JUnit' should be 5", StringUtilities.length("JUnit"), Matchers.is(5));
    }
}
