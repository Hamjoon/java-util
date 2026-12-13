package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Random;

public class StringUtilities_getRandomString_23_SBTest {

    @Test
    public void testGetRandomString() {
        // Use a deterministic Random so the test is repeatable
        Random random = new Random(12345L);

        // Case 1: minLen == maxLen -> length must be exactly that value
        int fixedLen = 7;
        String fixed = StringUtilities.getRandomString(random, fixedLen, fixedLen);
        assertNotNull("Result should not be null", fixed);
        assertEquals("Length should equal the fixed length", fixedLen, fixed.length());

        // Case 2: minLen < maxLen -> length must be within the inclusive range
        int min = 5;
        int max = 12;
        String variable = StringUtilities.getRandomString(random, min, max);
        assertNotNull("Result should not be null", variable);
        int varLen = variable.length();
        assertTrue("Length should be >= min", varLen >= min);
        assertTrue("Length should be <= max", varLen <= max);

        // Case 3: successive calls should produce different strings (high probability)
        String first = StringUtilities.getRandomString(random, min, max);
        String second = StringUtilities.getRandomString(random, min, max);
        assertNotEquals("Two successive calls should not return the same string", first, second);

        // Additional sanity check: ensure characters are printable (ASCII range 32‑126)
        for (char c : variable.toCharArray()) {
            assertTrue("Character should be printable ASCII", c >= 32 && c <= 126);
        }
    }
}
