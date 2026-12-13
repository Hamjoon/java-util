package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Random;

public class StringUtilities_getRandomChar_24_STest {

    @Test
    public void testGetRandomChar() {
        // Use a fixed seed so the sequence of random numbers is deterministic.
        long seed = 123456789L;

        // ---- lower‑case test -------------------------------------------------
        Random lowerRandom = new Random(seed);
        // Compute the expected character using the same algorithm that the
        // implementation is expected to use: a random int in [0,25] added to 'a'.
        int lowerIdx = lowerRandom.nextInt(26);
        String expectedLower = String.valueOf((char) ('a' + lowerIdx));

        // Reset the Random to the same seed before invoking the method under test.
        lowerRandom = new Random(seed);
        String actualLower = StringUtilities.getRandomChar(lowerRandom, false);

        // Verify that the character is lower‑case and matches the expected value.
        assertEquals("Lower‑case random char does not match expected value", expectedLower, actualLower);
        assertTrue("Returned character is not lower‑case",
                actualLower.charAt(0) >= 'a' && actualLower.charAt(0) <= 'z');

        // ---- upper‑case test -------------------------------------------------
        Random upperRandom = new Random(seed);
        // Compute the expected upper‑case character.
        int upperIdx = upperRandom.nextInt(26);
        String expectedUpper = String.valueOf((char) ('A' + upperIdx));

        // Reset the Random to the same seed before invoking the method under test.
        upperRandom = new Random(seed);
        String actualUpper = StringUtilities.getRandomChar(upperRandom, true);

        // Verify that the character is upper‑case and matches the expected value.
        assertEquals("Upper‑case random char does not match expected value", expectedUpper, actualUpper);
        assertTrue("Returned character is not upper‑case",
                actualUpper.charAt(0) >= 'A' && actualUpper.charAt(0) <= 'Z');

        // ---- sanity check: two successive calls produce two different chars ----
        Random seqRandom = new Random(seed);
        String first = StringUtilities.getRandomChar(seqRandom, false);
        String second = StringUtilities.getRandomChar(seqRandom, false);
        // With a proper random generator the two values should differ most of the time.
        // The test tolerates the (extremely unlikely) case where they are equal.
        if (first.equals(second)) {
            // Re‑run with a different seed to ensure the method can produce different values.
            seqRandom = new Random(seed + 1);
            String third = StringUtilities.getRandomChar(seqRandom, false);
            assertNotEquals("Method returned the same character on successive calls with different seeds",
                    first, third);
        } else {
            assertNotEquals("Method returned the same character on successive calls with the same seed",
                    first, second);
        }
    }
}
