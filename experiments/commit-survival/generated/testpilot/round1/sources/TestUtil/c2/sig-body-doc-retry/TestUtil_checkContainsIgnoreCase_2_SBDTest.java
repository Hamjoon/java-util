package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class TestUtil_checkContainsIgnoreCase_2_SBDTest {

    @Test
    public void testCheckContainsIgnoreCase() {
        // Basic positive case – tokens appear in order, different cases
        String source1 = "Error: NullPointerException at line 10 (method foo)";
        assertTrue(TestUtil.checkContainsIgnoreCase(source1,
                "nullpointerexception", "LINE", "method foo"));

        // Tokens appear out of order – the current implementation does NOT enforce order,
        // so this should be true.
        assertTrue(TestUtil.checkContainsIgnoreCase(source1,
                "LINE", "nullpointerexception"));

        // Missing token – should be false
        assertFalse(TestUtil.checkContainsIgnoreCase(source1,
                "nullpointerexception", "missingToken"));

        // Empty 'contains' array – by definition should be true
        assertTrue(TestUtil.checkContainsIgnoreCase(source1));

        // Tokens that are substrings of each other – order still matters for the
        // implementation, but both tokens are present somewhere in the string.
        String source2 = "abcde abcde";
        assertTrue(TestUtil.checkContainsIgnoreCase(source2, "abc", "cde"));
        // Here the second token starts before the first token ends in the original string,
        // but the implementation moves the search window forward, so it should still succeed.
        assertTrue(TestUtil.checkContainsIgnoreCase(source2, "abcde", "abcde"));
        // Wrong order for the same substrings – the implementation does NOT enforce order,
        // so this should be true as both substrings exist.
        assertTrue(TestUtil.checkContainsIgnoreCase(source2, "cde", "abc"));

        // Verify that the method is truly case‑insensitive
        String source3 = "MiXeD CaSe StRiNg";
        assertTrue(TestUtil.checkContainsIgnoreCase(source3, "mixed", "CASE", "string"));
        assertFalse(TestUtil.checkContainsIgnoreCase(source3, "mixed", "wrongcase"));
    }
}
