package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import java.util.Random;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.matchesPattern;

/**
 * Tests for {@link StringUtilities#getRandomString(java.util.Random, int, int)}.
 */
public class StringUtilities_getRandomString_23_SDTest {

    @Test
    public void testGetRandomString() {
        // Use a fixed seed so the output is deterministic.
        long seed = 123456789L;
        int length = 8; // minLen == maxLen forces exact length

        Random rand1 = new Random(seed);
        String result1 = StringUtilities.getRandomString(rand1, length, length);

        // Verify length is exactly the requested length.
        assertEquals("String length should be exactly " + length, length, result1.length());

        // Verify proper‑case: first character uppercase, the rest lowercase.
        assertTrue("First character must be uppercase", Character.isUpperCase(result1.charAt(0)));
        for (int i = 1; i < result1.length(); i++) {
            assertTrue("All subsequent characters must be lowercase", Character.isLowerCase(result1.charAt(i)));
        }

        // Verify only alphabetical characters are present.
        assertThat("String must consist of letters only and be proper‑case",
                result1, matchesPattern("^[A-Z][a-z]{" + (length - 1) + "}$"));

        // Re‑create the Random with the same seed and ensure the same string is produced.
        Random rand2 = new Random(seed);
        String result2 = StringUtilities.getRandomString(rand2, length, length);
        assertEquals("String generated with the same seed should be identical", result1, result2);
    }
}
