package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class TestUtil_checkContainsIgnoreCase_2_STest {

    @Test
    public void testCheckContainsIgnoreCase() {
        // Positive case: source contains all substrings, ignoring case
        String source = "The quick Brown Fox jumps over the lazy Dog";
        String[] contains = {"quick", "BROWN", "dog"};
        assertTrue("Should return true when all substrings are present ignoring case",
                TestUtil.checkContainsIgnoreCase(source, contains));

        // Negative case: one of the substrings is missing
        String[] missing = {"quick", "cat"};
        assertFalse("Should return false when a substring is not present",
                TestUtil.checkContainsIgnoreCase(source, missing));

        // Edge case: empty var‑args should be considered as 'nothing to find' → true
        assertTrue("Empty contains array should return true",
                TestUtil.checkContainsIgnoreCase(source));

        // Edge case: source is empty string, contains non‑empty substring → false
        assertFalse("Empty source cannot contain non‑empty substrings",
                TestUtil.checkContainsIgnoreCase("", "any"));

        // Edge case: both source and contains are empty → true
        assertTrue("Both source and contains empty should return true",
                TestUtil.checkContainsIgnoreCase("", new String[0]));
    }
}
