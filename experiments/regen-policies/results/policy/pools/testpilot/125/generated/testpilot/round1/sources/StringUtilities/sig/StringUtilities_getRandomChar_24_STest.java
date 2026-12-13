package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import java.util.Random;
import static org.junit.Assert.*;

public class StringUtilities_getRandomChar_24_STest {

    @Test
    public void testGetRandomChar() {
        // Use a fixed seed so the sequence of random numbers is deterministic.
        long seed = 123456789L;

        // ---- Test lower‑case generation ----
        Random randForExpectedLower = new Random(seed);
        int idxLower = randForExpectedLower.nextInt(26);               // the index the utility should use
        char expectedLower = (char) ('a' + idxLower);                  // expected character

        // The method under test must produce the same character when given a Random with the same seed.
        char actualLower = StringUtilities.getRandomChar(new Random(seed), false);
        assertEquals("Lower‑case character does not match expected value", expectedLower, actualLower);
        assertTrue("Result should be a lower‑case letter", actualLower >= 'a' && actualLower <= 'z');

        // ---- Test upper‑case generation ----
        Random randForExpectedUpper = new Random(seed);
        int idxUpper = randForExpectedUpper.nextInt(26);               // same first random int as above
        char expectedUpper = (char) ('A' + idxUpper);                  // expected upper‑case character

        char actualUpper = StringUtilities.getRandomChar(new Random(seed), true);
        assertEquals("Upper‑case character does not match expected value", expectedUpper, actualUpper);
        assertTrue("Result should be an upper‑case letter", actualUpper >= 'A' && actualUpper <= 'Z');

        // ---- Test that successive calls advance the Random sequence ----
        Random sharedRandom = new Random(seed);
        char first = StringUtilities.getRandomChar(sharedRandom, false);
        char second = StringUtilities.getRandomChar(sharedRandom, false);
        // With a proper implementation the two characters should differ most of the time;
        // we only assert that they are not *guaranteed* to be equal for this seed.
        assertNotEquals("Two successive calls should not return the same character for the same Random instance",
                        first, second);
    }
}
