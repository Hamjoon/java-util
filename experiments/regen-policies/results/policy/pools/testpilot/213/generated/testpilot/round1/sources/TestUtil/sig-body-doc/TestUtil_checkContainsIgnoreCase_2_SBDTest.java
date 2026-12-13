package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class TestUtil_checkContainsIgnoreCase_2_SBDTest {

    @Test
    public void testCheckContainsIgnoreCase() {
        // Positive case – tokens present in order, case‑insensitive
        assertTrue(TestUtil.checkContainsIgnoreCase("Hello World", "hello", "WORLD"));

        // Order matters – same tokens but wrong order should fail
        assertFalse(TestUtil.checkContainsIgnoreCase("Hello World", "world", "hello"));

        // Missing token – should return false
        assertFalse(TestUtil.checkContainsIgnoreCase("Hello World", "foo"));

        // Empty 'contains' array – should return true (nothing to check)
        assertTrue(TestUtil.checkContainsIgnoreCase("Anything", new String[] {}));

        // Repeated tokens – still true because order is satisfied
        assertTrue(TestUtil.checkContainsIgnoreCase("abc abc abc", "ABC", "abc"));

        // Overlapping substrings – ensure the method continues searching from the found index
        assertTrue(TestUtil.checkContainsIgnoreCase("ababa", "aba", "ba"));

        // Null source – should throw NullPointerException
        try {
            TestUtil.checkContainsIgnoreCase(null, "test");
            fail("Expected NullPointerException when source is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
