package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Random;

public class StringUtilities_getRandomString_23_SBDTest {

    @Test
    public void testGetRandomString() {
        // Use a deterministic Random so the test is repeatable
        Random random = new Random(12345L);

        // 1) Fixed length (min == max)
        int fixedLen = 5;
        String fixed = StringUtilities.getRandomString(random, fixedLen, fixedLen);
        assertEquals("String length should equal the fixed length", fixedLen, fixed.length());
        assertTrue("First character must be uppercase", Character.isUpperCase(fixed.charAt(0)));
        for (int i = 0; i < fixed.length(); i++) {
            assertTrue("All characters must be alphabetic", Character.isLetter(fixed.charAt(i)));
        }

        // 2) Variable length (min < max)
        int minLen = 3;
        int maxLen = 10;
        String variable = StringUtilities.getRandomString(random, minLen, maxLen);
        int varLen = variable.length();
        assertTrue("String length should be within the specified bounds",
                varLen >= minLen && varLen <= maxLen);
        assertTrue("First character must be uppercase", Character.isUpperCase(variable.charAt(0)));
        for (int i = 0; i < varLen; i++) {
            assertTrue("All characters must be alphabetic", Character.isLetter(variable.charAt(i)));
        }
    }
}
