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
        String expectedLower = String.valueOf((char) ('a' + idxLower)); // expected character as String

        // The method under test must produce the same character when given a Random with the same seed.
        String actualLower = StringUtilities.getRandomChar(new Random(seed), false);
        assertEquals("Lower‑case character does not match expected value", expectedLower, actualLower);
        assertTrue("Result should be a lower‑case letter",
                actualLower.length() == 1 &&
                actualLower.charAt(0) >= 'a' && actualLower.charAt(0) <= 'z');

        // ---- Test upper‑case generation ----
        Random randForExpectedUpper = new Random(seed);
        int idxUpper = randForExpectedUpper.nextInt(26);               // same first random int as above
        String expectedUpper = String.valueOf((char) ('A' + idxUpper)); // expected upper‑case character as String

        String actualUpper = StringUtilities.getRandomChar(new Random(seed), true);
        assertEquals("Upper‑case character does not match expected value", expectedUpper, actualUpper);
        assertTrue("Result should be an upper‑case letter",
                actualUpper.length() == 1 &&
                actualUpper.charAt(0) >= 'A' && actualUpper.charAt(0) <= 'Z');

        // ---- Test that successive calls advance the Random sequence ----
        Random sharedRandom = new Random(seed);
        String first = StringUtilities.getRandomChar(sharedRandom, false);
        String second = StringUtilities.getRandomChar(sharedRandom, false);
        // With a proper implementation the two characters should differ most of the time;
        // we only assert that they are not *guaranteed* to be equal for this seed.
        assertNotEquals("Two successive calls should not return the same character for the same Random instance",
                        first, second);
    }
}
