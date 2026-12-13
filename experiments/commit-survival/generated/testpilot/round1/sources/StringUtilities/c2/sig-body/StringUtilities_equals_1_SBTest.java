package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_equals_1_SBTest {

    @Test
    public void testEquals() {
        // identical reference (shortcut true)
        String s = "hello";
        assertTrue(StringUtilities.equals(s, s));

        // both null
        assertTrue(StringUtilities.equals(null, null));

        // one null
        assertFalse(StringUtilities.equals(s, null));
        assertFalse(StringUtilities.equals(null, s));

        // different lengths
        assertFalse(StringUtilities.equals("abc", "abcd"));

        // same content, both Strings
        assertTrue(StringUtilities.equals("test", "test"));
        assertFalse(StringUtilities.equals("test", "Test"));

        // same content, different CharSequence implementations
        StringBuilder sb = new StringBuilder("builder");
        StringBuffer sbuf = new StringBuffer("builder");
        assertTrue(StringUtilities.equals(sb, sbuf));

        // same content, mixed String and StringBuilder
        assertTrue(StringUtilities.equals("mixed", new StringBuilder("mixed")));

        // different content, same length
        assertFalse(StringUtilities.equals("abcd", "abce"));

        // using a mock CharSequence that returns specific chars
        CharSequence mock = Mockito.mock(CharSequence.class);
        Mockito.when(mock.length()).thenReturn(3);
        Mockito.when(mock.charAt(0)).thenReturn('f');
        Mockito.when(mock.charAt(1)).thenReturn('o');
        Mockito.when(mock.charAt(2)).thenReturn('o');
        assertTrue(StringUtilities.equals("foo", mock));

        // change one character in the mock – should now be false
        Mockito.when(mock.charAt(2)).thenReturn('x');
        assertFalse(StringUtilities.equals("foo", mock));
    }
}
