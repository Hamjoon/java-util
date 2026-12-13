package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Random;

/**
 * Tests for {@link StringUtilities#getRandomString(java.util.Random, int, int)}.
 */
public class StringUtilities_getRandomString_23_SBDTest {

    @Test
    public void testGetRandomString() {
        // deterministic Random so the result is repeatable
        Random random = new Random(0L);
        int minLen = 5;
        int maxLen = 10;

        // invoke the method under test
        String result = StringUtilities.getRandomString(random, minLen, maxLen);

        // 1. Length must be within the requested bounds
        assertTrue("Length out of bounds", result.length() >= minLen && result.length() <= maxLen);

        // 2. First character must be uppercase (proper‑case requirement)
        assertTrue("First character not uppercase", Character.isUpperCase(result.charAt(0)));

        // 3. All characters must be alphabetical letters
        for (int i = 0; i < result.length(); i++) {
            char c = result.charAt(i);
            assertTrue("Non‑alphabetic character at index " + i, Character.isLetter(c));
        }

        // 4. When min == max the length must be exactly that value
        Random random2 = new Random(0L);
        int fixedLen = 7;
        String fixedResult = StringUtilities.getRandomString(random2, fixedLen, fixedLen);
        assertEquals("Length should equal fixed value when min == max", fixedLen, fixedResult.length());
        assertTrue("First character not uppercase in fixed‑len case", Character.isUpperCase(fixedResult.charAt(0)));
    }
}
