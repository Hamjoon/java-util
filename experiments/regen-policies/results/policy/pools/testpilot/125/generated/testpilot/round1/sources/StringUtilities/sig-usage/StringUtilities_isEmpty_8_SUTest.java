package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_isEmpty_8_SUTest {

    @Test
    public void testIsEmpty() {
        // null should be considered empty
        assertTrue("null should be empty", StringUtilities.isEmpty(null));

        // empty String
        assertTrue("empty String should be empty", StringUtilities.isEmpty(""));

        // empty StringBuilder (implements CharSequence)
        assertTrue("empty StringBuilder should be empty", StringUtilities.isEmpty(new StringBuilder()));

        // non‑empty String
        assertFalse("non‑empty String should not be empty", StringUtilities.isEmpty("abc"));

        // non‑empty StringBuilder
        assertFalse("non‑empty StringBuilder should not be empty", StringUtilities.isEmpty(new StringBuilder("xyz")));

        // custom CharSequence with length 0
        CharSequence emptyCustom = new CharSequence() {
            @Override public int length() { return 0; }
            @Override public char charAt(int index) { throw new IndexOutOfBoundsException(); }
            @Override public CharSequence subSequence(int start, int end) { return ""; }
            @Override public String toString() { return ""; }
        };
        assertTrue("custom empty CharSequence should be empty", StringUtilities.isEmpty(emptyCustom));

        // custom CharSequence with length > 0
        CharSequence nonEmptyCustom = new CharSequence() {
            @Override public int length() { return 5; }
            @Override public char charAt(int index) { return "hello".charAt(index); }
            @Override public CharSequence subSequence(int start, int end) { return "hello".subSequence(start, end); }
            @Override public String toString() { return "hello"; }
        };
        assertFalse("custom non‑empty CharSequence should not be empty", StringUtilities.isEmpty(nonEmptyCustom));
    }
}
