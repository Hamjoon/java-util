package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Random;

public class StringUtilities_getRandomString_23_SUTest {

    @Test
    public void testGetRandomString() {
        // deterministic random source
        Random random = new Random(12345L);
        String result = StringUtilities.getRandomString(random, 5, 10);
        assertNotNull("Result should not be null", result);
        assertTrue("Length should be between 5 and 10 inclusive",
                result.length() >= 5 && result.length() <= 10);
        // first character must be uppercase, the rest lowercase
        assertTrue("First character must be uppercase",
                Character.isUpperCase(result.charAt(0)));
        for (int i = 1; i < result.length(); i++) {
            assertTrue("Character at index " + i + " must be lowercase",
                    Character.isLowerCase(result.charAt(i)));
        }

        // edge case: minLen == maxLen, ensure exact length and same character rules
        Random randomFixed = new Random(54321L);
        int fixedLen = 7;
        String fixedResult = StringUtilities.getRandomString(randomFixed, fixedLen, fixedLen);
        assertNotNull("Fixed length result should not be null", fixedResult);
        assertEquals("Length must equal the fixed length", fixedLen, fixedResult.length());
        assertTrue("First character must be uppercase in fixed length result",
                Character.isUpperCase(fixedResult.charAt(0)));
        for (int i = 1; i < fixedResult.length(); i++) {
            assertTrue("Character at index " + i + " must be lowercase in fixed length result",
                    Character.isLowerCase(fixedResult.charAt(i)));
        }
    }
}
