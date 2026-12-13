package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Random;

public class StringUtilities_getRandomString_23_SBTest {

    @Test
    public void testGetRandomString() {
        // deterministic random to make the test repeatable
        Random rand = new Random(42L);
        int minLen = 5;
        int maxLen = 10;

        String result = StringUtilities.getRandomString(rand, minLen, maxLen);
        assertNotNull("Result should not be null", result);
        assertTrue("Length should be within the requested bounds",
                result.length() >= minLen && result.length() <= maxLen);
        assertTrue("First character must be a letter", Character.isLetter(result.charAt(0)));

        // same seed must produce the same string (idempotence of the algorithm)
        Random randCopy = new Random(42L);
        String resultCopy = StringUtilities.getRandomString(randCopy, minLen, maxLen);
        assertEquals("Same seed should yield identical strings", result, resultCopy);

        // when minLen == maxLen the length must be exactly that value
        Random fixedRand = new Random(99L);
        int fixedLen = 7;
        String fixedResult = StringUtilities.getRandomString(fixedRand, fixedLen, fixedLen);
        assertEquals("Length must equal the fixed value when min == max", fixedLen, fixedResult.length());
        assertTrue("First character must still be a letter", Character.isLetter(fixedResult.charAt(0)));
    }
}
