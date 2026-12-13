package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Random;

/**
 * Tests for {@link StringUtilities#getRandomChar(java.util.Random, boolean)}.
 */
public class StringUtilities_getRandomChar_24_SUTest {

    @Test
    public void testGetRandomChar() {
        // Use a fixed seed so the test is deterministic.
        Random random = new Random(12345L);

        // Upper‑case request
        String upper = StringUtilities.getRandomChar(random, true);
        assertNotNull("Result must not be null", upper);
        assertEquals("Result must be a single character", 1, upper.length());
        char uc = upper.charAt(0);
        assertTrue("Upper‑case flag should produce an upper‑case letter", Character.isUpperCase(uc));
        assertTrue("Upper‑case letter must be within A‑Z", uc >= 'A' && uc <= 'Z');

        // Lower‑case request (continues the same Random sequence)
        String lower = StringUtilities.getRandomChar(random, false);
        assertNotNull("Result must not be null", lower);
        assertEquals("Result must be a single character", 1, lower.length());
        char lc = lower.charAt(0);
        assertTrue("Upper‑case flag false should produce a lower‑case letter", Character.isLowerCase(lc));
        assertTrue("Lower‑case letter must be within a‑z", lc >= 'a' && lc <= 'z');

        // Ensure the two generated characters are not the same (highly probable with a good RNG)
        // This is an additional sanity check, not a strict requirement of the API.
        assertNotEquals("Upper‑case and lower‑case characters should differ", uc, lc);
    }
}
