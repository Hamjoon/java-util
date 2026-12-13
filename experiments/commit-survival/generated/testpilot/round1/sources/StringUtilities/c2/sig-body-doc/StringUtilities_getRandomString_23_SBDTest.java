package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Random;

public class StringUtilities_getRandomString_23_SBDTest {

    @Test
    public void testGetRandomString() {
        // Test a range where minLen < maxLen
        Random random = new Random(42L); // deterministic seed
        String result = StringUtilities.getRandomString(random, 5, 10);

        // Length must be within the requested bounds
        assertTrue("Length out of bounds", result.length() >= 5 && result.length() <= 10);

        // First character must be uppercase A‑Z
        assertTrue("First character not uppercase", Character.isUpperCase(result.charAt(0)));

        // All characters must be alphabetic (A‑Z or a‑z)
        for (int i = 0; i < result.length(); i++) {
            char c = result.charAt(i);
            assertTrue("Non‑alphabetic character at index " + i, Character.isLetter(c));
        }

        // Test the edge case where minLen == maxLen
        Random randomExact = new Random(99L);
        String exact = StringUtilities.getRandomString(randomExact, 7, 7);
        assertEquals("Exact length not respected", 7, exact.length());
        assertTrue("First character not uppercase in exact case", Character.isUpperCase(exact.charAt(0)));
        for (int i = 0; i < exact.length(); i++) {
            assertTrue("Non‑alphabetic character at index " + i + " in exact case",
                       Character.isLetter(exact.charAt(i)));
        }
    }
}
