package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Random;

public class StringUtilities_getRandomString_23_SBDUTest {

    @Test
    public void testGetRandomString() {
        // Test a range (5‑10) with a fixed seed – the result must be reproducible
        Random randomRange = new Random(12345L);
        String ranged = StringUtilities.getRandomString(randomRange, 5, 10);

        // Length must be within the requested bounds
        assertTrue("Length out of bounds", ranged.length() >= 5 && ranged.length() <= 10);

        // First character must be uppercase, the rest lowercase
        assertTrue("First character not uppercase", Character.isUpperCase(ranged.charAt(0)));
        for (int i = 1; i < ranged.length(); i++) {
            assertTrue("Character at index " + i + " not lowercase", Character.isLowerCase(ranged.charAt(i)));
        }

        // All characters must be alphabetic
        assertTrue("String contains non‑alphabetic characters", ranged.matches("[A-Za-z]+"));

        // Test the exact‑length case (min == max) with another fixed seed
        Random randomExact = new Random(54321L);
        String exact = StringUtilities.getRandomString(randomExact, 7, 7);
        assertEquals("Exact length not honoured", 7, exact.length());
        assertTrue("First character not uppercase in exact case", Character.isUpperCase(exact.charAt(0)));
        for (int i = 1; i < exact.length(); i++) {
            assertTrue("Character at index " + i + " not lowercase in exact case", Character.isLowerCase(exact.charAt(i)));
        }
        assertTrue("Exact case string contains non‑alphabetic characters", exact.matches("[A-Za-z]+"));
    }
}
