package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import java.util.Random;
import static org.junit.Assert.*;

public class StringUtilities_getRandomString_23_SBTest {

    @Test
    public void testGetRandomString() {
        // deterministic result with a known seed
        Random rand = new Random(12345L);
        String s = StringUtilities.getRandomString(rand, 5, 10);
        assertNotNull("Result should not be null", s);
        assertTrue("Length should be within the specified bounds",
                s.length() >= 5 && s.length() <= 10);

        // same seed must produce the same string
        Random randCopy = new Random(12345L);
        String sCopy = StringUtilities.getRandomString(randCopy, 5, 10);
        assertEquals("Same seed must yield identical strings", s, sCopy);

        // when minLen == maxLen the length must be exactly that value
        Random fixedRand = new Random(54321L);
        String fixed = StringUtilities.getRandomString(fixedRand, 7, 7);
        assertEquals("Length must equal minLen when minLen == maxLen", 7, fixed.length());

        // ensure all characters are printable (non‑control)
        for (char c : fixed.toCharArray()) {
            assertFalse("String should not contain ISO control characters", Character.isISOControl(c));
        }
    }
}
