package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Random;

public class StringUtilities_getRandomString_23_SBDUTest {

    @Test
    public void testGetRandomString() {
        // Fixed‑seed Random to guarantee deterministic output when minLen == maxLen
        Random randomFixed = new Random(42L);
        String fixed = StringUtilities.getRandomString(randomFixed, 5, 5);
        assertEquals("String length should equal the fixed bound", 5, fixed.length());
        assertTrue("First character must be uppercase", Character.isUpperCase(fixed.charAt(0)));
        for (int i = 1; i < fixed.length(); i++) {
            assertTrue("Subsequent characters must be lowercase", Character.isLowerCase(fixed.charAt(i)));
        }

        // Re‑run with the same seed to prove determinism
        Random randomFixed2 = new Random(42L);
        String fixed2 = StringUtilities.getRandomString(randomFixed2, 5, 5);
        assertEquals("Repeated call with same seed must produce identical string", fixed, fixed2);

        // Variable length range test
        Random randomRange = new Random(99L);
        String ranged = StringUtilities.getRandomString(randomRange, 3, 8);
        int len = ranged.length();
        assertTrue("Length must be within the specified bounds", len >= 3 && len <= 8);
        assertTrue("First character must be uppercase", Character.isUpperCase(ranged.charAt(0)));
        for (int i = 1; i < len; i++) {
            assertTrue("All other characters must be lowercase", Character.isLowerCase(ranged.charAt(i)));
        }
    }
}
