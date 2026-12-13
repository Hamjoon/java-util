package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Random;

public class StringUtilities_getRandomString_23_SBUTest {

    @Test
    public void testGetRandomString() {
        // deterministic Random so the result is repeatable
        Random random = new Random(12345L);
        int minLen = 5;
        int maxLen = 10;

        String result = StringUtilities.getRandomString(random, minLen, maxLen);

        // basic sanity checks
        assertNotNull("Result should not be null", result);
        assertTrue("Length should be within the requested bounds",
                result.length() >= minLen && result.length() <= maxLen);

        // first character must be upper‑case, the rest lower‑case
        assertTrue("First character should be upper‑case",
                Character.isUpperCase(result.charAt(0)));
        for (int i = 1; i < result.length(); i++) {
            assertTrue("Character at index " + i + " should be lower‑case",
                    Character.isLowerCase(result.charAt(i)));
        }

        // same seed must produce the same string
        Random randomCopy = new Random(12345L);
        String repeat = StringUtilities.getRandomString(randomCopy, minLen, maxLen);
        assertEquals("Same seed must yield identical string", result, repeat);

        // when minLen == maxLen the length must be exactly that value
        Random fixedRandom = new Random(9876L);
        int fixedLen = 7;
        String fixed = StringUtilities.getRandomString(fixedRandom, fixedLen, fixedLen);
        assertEquals("Length should equal the fixed length when min == max", fixedLen, fixed.length());
    }
}
