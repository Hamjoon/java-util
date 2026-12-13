package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Random;

public class StringUtilities_getRandomString_23_SBDTest {

    @Test
    public void testGetRandomString() {
        // Use a fixed seed so the test is deterministic
        Random random = new Random(42L);
        int minLen = 5;
        int maxLen = 5; // forces length to be exactly minLen

        String result = StringUtilities.getRandomString(random, minLen, maxLen);

        // Verify length is within the requested bounds (exactly minLen here)
        assertEquals("String length should equal minLen when minLen == maxLen", minLen, result.length());

        // Verify first character is uppercase
        char firstChar = result.charAt(0);
        assertTrue("First character should be uppercase", Character.isUpperCase(firstChar));

        // Verify remaining characters are lowercase alphabetical characters
        for (int i = 1; i < result.length(); i++) {
            char c = result.charAt(i);
            assertTrue("Character at position " + i + " should be lowercase", Character.isLowerCase(c));
        }

        // Verify the whole string matches the expected pattern: one uppercase followed by lowercase letters
        assertThat("String should match proper‑case pattern", result, Matchers.matchesPattern("[A-Z][a-z]{4}"));
    }
}
