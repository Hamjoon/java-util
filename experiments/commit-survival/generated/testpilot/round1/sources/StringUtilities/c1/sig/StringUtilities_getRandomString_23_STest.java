package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Random;

public class StringUtilities_getRandomString_23_STest {

    @Test
    public void testGetRandomString() {
        // Deterministic result when minLen == maxLen
        Random rand1 = new Random(12345L);
        String s1 = StringUtilities.getRandomString(rand1, 5, 5);
        assertNotNull("String should not be null", s1);
        assertEquals("Length should be exactly the requested size", 5, s1.length());

        // Same seed must produce the same string
        Random rand2 = new Random(12345L);
        String s2 = StringUtilities.getRandomString(rand2, 5, 5);
        assertEquals("Strings generated with the same seed must be equal", s1, s2);

        // Variable length: result must be within the supplied bounds
        Random rand3 = new Random(54321L);
        String s3 = StringUtilities.getRandomString(rand3, 3, 8);
        assertNotNull("String should not be null", s3);
        int len = s3.length();
        assertTrue("Length should be between minLen and maxLen inclusive", len >= 3 && len <= 8);

        // Basic sanity check: characters should be printable ASCII (the implementation uses alphanumerics,
        // which are a subset of printable ASCII)
        for (char c : s3.toCharArray()) {
            assertTrue("Character should be printable ASCII", c >= 32 && c <= 126);
        }
    }
}
