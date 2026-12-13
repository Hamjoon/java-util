package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_equals_1_SDTest {

    @Test
    public void testEquals() {
        // both null -> true
        assertTrue(StringUtilities.equals(null, null));

        // one null, one non‑null -> false
        assertFalse(StringUtilities.equals(null, "nonnull"));
        assertFalse(StringUtilities.equals("nonnull", null));

        // equal strings -> true
        assertTrue(StringUtilities.equals("hello", "hello"));
        assertTrue(StringUtilities.equals("", ""));

        // different strings -> false
        assertFalse(StringUtilities.equals("hello", "world"));
        assertFalse(StringUtilities.equals("hello", "Hello")); // case‑sensitive

        // case‑sensitivity check
        assertFalse(StringUtilities.equals("abc", "ABC"));

        // different CharSequence implementations but same content -> true
        StringBuilder sb = new StringBuilder("builder");
        StringBuffer sbuf = new StringBuffer("builder");
        assertTrue(StringUtilities.equals(sb, "builder"));
        assertTrue(StringUtilities.equals(sbuf, sb));
        assertTrue(StringUtilities.equals(sbuf, "builder"));

        // custom CharSequence implementation
        CharSequence custom = new CharSequence() {
            private final char[] data = {'c','u','s','t','o','m'};
            @Override public int length() { return data.length; }
            @Override public char charAt(int index) { return data[index]; }
            @Override public CharSequence subSequence(int start, int end) { return new String(data, start, end - start); }
            @Override public String toString() { return new String(data); }
        };
        assertTrue(StringUtilities.equals(custom, "custom"));
        assertFalse(StringUtilities.equals(custom, "Custom"));
    }
}
