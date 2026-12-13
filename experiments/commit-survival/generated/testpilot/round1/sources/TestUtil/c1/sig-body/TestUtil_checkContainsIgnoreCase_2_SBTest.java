package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class TestUtil_checkContainsIgnoreCase_2_SBTest {

    @Test
    public void testCheckContainsIgnoreCase() {
        // Basic positive case – different capitalisation, correct order
        assertTrue(TestUtil.checkContainsIgnoreCase("HelloWorld", "hello", "WORLD"));

        // Order matters – same tokens but wrong order should fail
        assertFalse(TestUtil.checkContainsIgnoreCase("HelloWorld", "WORLD", "hello"));

        // Mixed case with characters after the first match
        assertTrue(TestUtil.checkContainsIgnoreCase("abcXYZdef", "XYZ", "Def"));

        // Wrong order again – should be false
        assertFalse(TestUtil.checkContainsIgnoreCase("abcXYZdef", "def", "xyz"));

        // Empty var‑args – method should return true (nothing to check)
        assertTrue(TestUtil.checkContainsIgnoreCase("anyString"));

        // Empty string as a token – indexOf("") is 0, so it always matches
        assertTrue(TestUtil.checkContainsIgnoreCase("nonEmpty", ""));

        // Multiple empty tokens – still true
        assertTrue(TestUtil.checkContainsIgnoreCase("nonEmpty", "", "", ""));

        // Token not present at all – should be false
        assertFalse(TestUtil.checkContainsIgnoreCase("sample text", "missing"));

        // Token present but with intervening characters that break the sequential search
        // "abXc" contains "ab" and "c" but not in a way that satisfies the algorithm
        assertFalse(TestUtil.checkContainsIgnoreCase("abXc", "ab", "c"));
    }
}
