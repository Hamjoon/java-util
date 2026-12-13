package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Random;

/**
 * Tests for {@link StringUtilities#getRandomString(java.util.Random, int, int)}.
 */
public class StringUtilities_getRandomString_23_STest {

    @Test
    public void testGetRandomString() {
        // Use a fixed seed so the output is deterministic.
        Random random = new Random(12345L);

        // Case 1: minLen == maxLen – the length must be exactly that value.
        String fixedLength = StringUtilities.getRandomString(random, 5, 5);
        assertEquals("String length should be exactly 5", 5, fixedLength.length());
        // The implementation uses alphanumeric characters (a‑z, A‑Z, 0‑9) in the current library.
        assertThat("String should contain only alphanumeric characters",
                fixedLength, Matchers.matchesPattern("[A-Za-z0-9]+"));

        // Case 2: minLen < maxLen – the length must be within the inclusive range.
        String variableLength = StringUtilities.getRandomString(random, 3, 8);
        int len = variableLength.length();
        assertTrue("String length should be between 3 and 8 inclusive", len >= 3 && len <= 8);
        assertThat("String should contain only alphanumeric characters",
                variableLength, Matchers.matchesPattern("[A-Za-z0-9]+"));

        // Additional sanity: two successive calls with the same Random instance should produce
        // different strings (unless the length range forces the same length and the random
        // generator happens to repeat the same sequence, which is extremely unlikely with
        // the chosen seed).
        String next = StringUtilities.getRandomString(random, 5, 5);
        assertNotEquals("Two successive calls should not return the same string", fixedLength, next);
    }
}
