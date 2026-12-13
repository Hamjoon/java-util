package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class StringUtilities_isEmpty_8_STest {

    @Test
    public void testIsEmpty() {
        // null should be considered empty
        assertTrue(StringUtilities.isEmpty(null));

        // empty String
        assertTrue(StringUtilities.isEmpty(""));

        // empty StringBuilder (implements CharSequence)
        assertTrue(StringUtilities.isEmpty(new StringBuilder()));

        // non‑empty String
        assertFalse(StringUtilities.isEmpty("foo"));

        // non‑empty StringBuilder
        assertFalse(StringUtilities.isEmpty(new StringBuilder("bar")));

        // whitespace only string is NOT empty
        assertFalse(StringUtilities.isEmpty("   "));

        // custom CharSequence with length 0
        CharSequence emptySeq = new CharSequence() {
            public int length() { return 0; }
            public char charAt(int index) { throw new IndexOutOfBoundsException(); }
            public CharSequence subSequence(int start, int end) { return this; }
            public String toString() { return ""; }
        };
        assertTrue(StringUtilities.isEmpty(emptySeq));

        // custom CharSequence with length > 0
        CharSequence nonEmptySeq = new CharSequence() {
            public int length() { return 5; }
            public char charAt(int index) { return "hello".charAt(index); }
            public CharSequence subSequence(int start, int end) { return "hello".subSequence(start, end); }
            public String toString() { return "hello"; }
        };
        assertFalse(StringUtilities.isEmpty(nonEmptySeq));
    }
}
