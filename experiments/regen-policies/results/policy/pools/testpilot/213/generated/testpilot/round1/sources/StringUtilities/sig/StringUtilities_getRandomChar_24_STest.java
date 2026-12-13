package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Random;

public class StringUtilities_getRandomChar_24_STest {

    @Test
    public void testGetRandomChar() {
        // Use a deterministic Random so the result is repeatable
        Random randLower = new Random(12345L);
        String lower = StringUtilities.getRandomChar(randLower, false);
        assertNotNull("Result should not be null", lower);
        assertEquals("Result should be a single character", 1, lower.length());
        char lc = lower.charAt(0);
        assertTrue("Character should be lowercase", Character.isLowerCase(lc));
        assertTrue("Character should be within a‑z", lc >= 'a' && lc <= 'z');

        // Reset the seed for the uppercase test to get a comparable sequence
        Random randUpper = new Random(12345L);
        String upper = StringUtilities.getRandomChar(randUpper, true);
        assertNotNull("Result should not be null", upper);
        assertEquals("Result should be a single character", 1, upper.length());
        char uc = upper.charAt(0);
        assertTrue("Character should be uppercase", Character.isUpperCase(uc));
        assertTrue("Character should be within A‑Z", uc >= 'A' && uc <= 'Z');

        // Verify that successive calls produce different characters (basic randomness check)
        String anotherLower = StringUtilities.getRandomChar(new Random(), false);
        assertNotEquals("Two successive calls should not always return the same character",
                lower, anotherLower);
    }
}
