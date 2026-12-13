package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link StringUtilities#isEmpty(CharSequence)}.
 */
public class StringUtilities_isEmpty_8_STest {

    @Test
    public void testIsEmpty() {
        // null should be considered empty
        assertTrue("null should be empty", StringUtilities.isEmpty(null));

        // Empty CharSequence implementations
        assertTrue("empty String should be empty", StringUtilities.isEmpty(""));
        assertTrue("empty StringBuilder should be empty", StringUtilities.isEmpty(new StringBuilder()));
        assertTrue("empty StringBuffer should be empty", StringUtilities.isEmpty(new StringBuffer()));

        // Custom CharSequence with length 0
        CharSequence zeroLength = new CharSequence() {
            @Override public int length() { return 0; }
            @Override public char charAt(int index) { throw new IndexOutOfBoundsException(); }
            @Override public CharSequence subSequence(int start, int end) { return this; }
            @Override public String toString() { return ""; }
        };
        assertTrue("custom zero‑length CharSequence should be empty", StringUtilities.isEmpty(zeroLength));

        // Non‑empty CharSequence implementations
        assertFalse("non‑empty String should not be empty", StringUtilities.isEmpty("abc"));
        assertFalse("non‑empty StringBuilder should not be empty", StringUtilities.isEmpty(new StringBuilder("xyz")));
        assertFalse("non‑empty StringBuffer should not be empty", StringUtilities.isEmpty(new StringBuffer("123")));

        // Custom CharSequence with length > 0
        CharSequence nonEmpty = new CharSequence() {
            @Override public int length() { return 5; }
            @Override public char charAt(int index) { return "hello".charAt(index); }
            @Override public CharSequence subSequence(int start, int end) { return "hello".subSequence(start, end); }
            @Override public String toString() { return "hello"; }
        };
        assertFalse("custom non‑empty CharSequence should not be empty", StringUtilities.isEmpty(nonEmpty));
    }
}
