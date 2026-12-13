package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Random;
import java.util.Set;
import java.util.HashSet;

public class StringUtilities_getRandomChar_24_SUTest {

    @Test
    public void testGetRandomChar() {
        // Verify uppercase characters
        Random randUpper = new Random(42L);
        for (int i = 0; i < 100; i++) {
            String s = StringUtilities.getRandomChar(randUpper, true);
            assertNotNull("Result should not be null", s);
            assertEquals("Result should be a single character", 1, s.length());
            char c = s.charAt(0);
            assertTrue("Uppercase character expected, got: " + c, c >= 'A' && c <= 'Z');
        }

        // Verify lowercase characters
        Random randLower = new Random(42L);
        for (int i = 0; i < 100; i++) {
            String s = StringUtilities.getRandomChar(randLower, false);
            assertNotNull("Result should not be null", s);
            assertEquals("Result should be a single character", 1, s.length());
            char c = s.charAt(0);
            assertTrue("Lowercase character expected, got: " + c, c >= 'a' && c <= 'z');
        }

        // Verify that the method produces more than one distinct character (basic randomness check)
        Random rand = new Random(123L);
        Set<Character> upperSet = new HashSet<>();
        Set<Character> lowerSet = new HashSet<>();
        for (int i = 0; i < 50; i++) {
            upperSet.add(StringUtilities.getRandomChar(rand, true).charAt(0));
            lowerSet.add(StringUtilities.getRandomChar(rand, false).charAt(0));
        }
        assertTrue("Uppercase set should contain multiple distinct characters", upperSet.size() > 1);
        assertTrue("Lowercase set should contain multiple distinct characters", lowerSet.size() > 1);
    }
}
