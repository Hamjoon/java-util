package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class TestUtil_checkContainsIgnoreCase_2_STest {

    @Test
    public void testCheckContainsIgnoreCase() {
        // Simple positive match, case‑insensitive
        assertTrue(TestUtil.checkContainsIgnoreCase("Hello World", "world"));
        // Another positive match, different case
        assertTrue(TestUtil.checkContainsIgnoreCase("Hello World", "HELLO"));
        // Multiple candidates, one matches
        assertTrue(TestUtil.checkContainsIgnoreCase("The quick brown fox", "cat", "FOX"));
        // No candidate matches
        assertFalse(TestUtil.checkContainsIgnoreCase("Java programming", "python", "ruby"));
        // Empty source string cannot contain a non‑empty token
        assertFalse(TestUtil.checkContainsIgnoreCase("", "anything"));
        // Null source string – should be treated as not containing anything
        assertFalse(TestUtil.checkContainsIgnoreCase(null, "null"));
        // Null var‑args array – should be treated as no tokens to search for
        assertFalse(TestUtil.checkContainsIgnoreCase("some text", (String[]) null));
        // No var‑args supplied – also no tokens to search for
        assertFalse(TestUtil.checkContainsIgnoreCase("some text"));
        // Var‑args containing a single null element – should be ignored and result in false
        assertFalse(TestUtil.checkContainsIgnoreCase("abc", (String) null));
        // Empty string token – an empty string is considered to be contained in any non‑null source
        assertTrue(TestUtil.checkContainsIgnoreCase("anything", ""));
    }
}
