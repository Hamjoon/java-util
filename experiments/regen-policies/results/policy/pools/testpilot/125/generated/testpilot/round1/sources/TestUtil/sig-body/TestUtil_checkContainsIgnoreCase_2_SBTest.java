package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class TestUtil_checkContainsIgnoreCase_2_SBTest {

    @Test
    public void testCheckContainsIgnoreCase() {
        String source = "The quick Brown Fox jumps over the lazy dog";

        // Basic positive cases – different capitalisation, correct order
        assertTrue(TestUtil.checkContainsIgnoreCase(source, "quick", "brown", "fox"));
        assertTrue(TestUtil.checkContainsIgnoreCase(source, "THE", "lazy"));
        assertTrue(TestUtil.checkContainsIgnoreCase(source, "quick", "brown", "fox", "jumps", "over"));

        // Order matters – should be false when the required sequence is not present
        assertFalse(TestUtil.checkContainsIgnoreCase(source, "fox", "quick"));
        assertFalse(TestUtil.checkContainsIgnoreCase(source, "quick", "cat"));

        // Single element not present
        assertFalse(TestUtil.checkContainsIgnoreCase(source, "cat"));

        // Empty var‑args – by definition the method returns true (nothing to check)
        assertTrue(TestUtil.checkContainsIgnoreCase(source));

        // Empty source string
        assertTrue(TestUtil.checkContainsIgnoreCase("", new String[0])); // no requirements → true
        assertFalse(TestUtil.checkContainsIgnoreCase("", "anything"));   // cannot contain anything

        // Source contains the same word multiple times – method should still succeed
        String repeated = "abc abc abc";
        assertTrue(TestUtil.checkContainsIgnoreCase(repeated, "ABC", "abc"));
        // But if the second token appears before the first in the source, it fails
        assertFalse(TestUtil.checkContainsIgnoreCase(repeated, "abc", "ABC", "xyz"));
    }
}
