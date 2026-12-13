package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Random;

/**
 * Tests for {@link StringUtilities#getRandomString(java.util.Random, int, int)}.
 */
public class StringUtilities_getRandomString_23_SUTest {

    @Test
    public void testGetRandomString() {
        // Arrange – a deterministic Random so the test is repeatable
        Random random = new Random(12345L);
        int minLen = 5;
        int maxLen = 5;   // force a fixed length for easier assertions

        // Act – first call
        String first = StringUtilities.getRandomString(random, minLen, maxLen);

        // Assert – length is within the requested bounds
        assertNotNull(first);
        assertEquals("String length should equal the fixed length", minLen, first.length());

        // Assert – first character is uppercase, the rest are lowercase letters
        char firstChar = first.charAt(0);
        assertTrue("First character should be uppercase", Character.isUpperCase(firstChar));
        for (int i = 1; i < first.length(); i++) {
            char c = first.charAt(i);
            assertTrue("Subsequent characters should be lowercase", Character.isLowerCase(c));
        }

        // Act – second call (same Random instance, should produce a different string)
        String second = StringUtilities.getRandomString(random, minLen, maxLen);

        // Assert – second string also respects the contract
        assertNotNull(second);
        assertEquals(minLen, second.length());
        assertTrue("First character of second string should be uppercase",
                Character.isUpperCase(second.charAt(0)));
        for (int i = 1; i < second.length(); i++) {
            assertTrue("Subsequent characters of second string should be lowercase",
                    Character.isLowerCase(second.charAt(i)));
        }

        // Assert – the two generated strings are not equal (randomness)
        assertNotEquals("Two successive calls should not return the same string", first, second);
    }
}
