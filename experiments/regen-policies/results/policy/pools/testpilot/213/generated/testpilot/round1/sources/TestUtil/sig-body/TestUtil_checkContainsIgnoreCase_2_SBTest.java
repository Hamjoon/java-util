package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class TestUtil_checkContainsIgnoreCase_2_SBTest {

    @Test
    public void testCheckContainsIgnoreCase() {
        // Positive case: substrings present in order, case‑insensitive
        assertTrue(TestUtil.checkContainsIgnoreCase("HelloWorld", "hello", "world"));

        // Negative case: substrings present but out of order
        assertFalse(TestUtil.checkContainsIgnoreCase("worldHello", "hello", "world"));

        // Positive case with mixed case and multiple substrings
        assertTrue(TestUtil.checkContainsIgnoreCase("AbcDefGhi", "ABC", "def", "GHI"));

        // Edge case: empty var‑args should return true (nothing to check)
        assertTrue(TestUtil.checkContainsIgnoreCase("any source text", new String[]{}));

        // Negative case: one of the required substrings is missing
        assertFalse(TestUtil.checkContainsIgnoreCase("some text", "missing"));

        // Negative case: substrings present but order does not match the required sequence
        assertFalse(TestUtil.checkContainsIgnoreCase("abcXYZdef", "def", "abc"));
    }
}
