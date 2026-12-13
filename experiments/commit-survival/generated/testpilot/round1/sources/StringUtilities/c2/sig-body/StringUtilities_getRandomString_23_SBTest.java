package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Random;

/**
 * Tests for {@link StringUtilities#getRandomString(java.util.Random, int, int)}.
 */
public class StringUtilities_getRandomString_23_SBTest {

    @Test
    public void testGetRandomString() {
        // Test that the length is always within the supplied bounds.
        Random rng = new Random(12345L);
        int minLen = 5;
        int maxLen = 10;
        String result = StringUtilities.getRandomString(rng, minLen, maxLen);
        assertNotNull("Result should never be null", result);
        assertTrue("Length should be >= minLen", result.length() >= minLen);
        assertTrue("Length should be <= maxLen", result.length() <= maxLen);

        // The first character is generated with the flag i == 0, which in the
        // implementation of getRandomChar means it must be a letter (not a digit).
        char first = result.charAt(0);
        assertTrue("First character should be a letter", Character.isLetter(first));

        // All subsequent characters should be alphanumeric (letter or digit).
        for (int i = 1; i < result.length(); i++) {
            char c = result.charAt(i);
            assertTrue("Character at position " + i + " should be alphanumeric",
                       Character.isLetterOrDigit(c));
        }

        // When minLen == maxLen the length is deterministic.
        Random rngFixed = new Random(98765L);
        int fixedLen = 4;
        String fixedResult = StringUtilities.getRandomString(rngFixed, fixedLen, fixedLen);
        assertEquals("When minLen == maxLen the result length must equal that value",
                     fixedLen, fixedResult.length());
    }
}
