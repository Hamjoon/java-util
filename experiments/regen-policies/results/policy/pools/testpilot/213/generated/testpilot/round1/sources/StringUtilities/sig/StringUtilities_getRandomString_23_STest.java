package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Random;

/**
 * Tests for {@link StringUtilities#getRandomString(java.util.Random, int, int)}.
 */
public class StringUtilities_getRandomString_23_STest {

    @Test
    public void testGetRandomString() {
        // -----------------------------------------------------------------
        // 1. Variable length: ensure length is within the supplied bounds and
        //    characters are printable ASCII (the implementation uses only
        //    printable characters).
        // -----------------------------------------------------------------
        Random variableRand = new Random(12345L);
        for (int i = 0; i < 30; i++) {
            String s = StringUtilities.getRandomString(variableRand, 5, 10);
            assertNotNull("Returned string must not be null", s);
            assertTrue("Length " + s.length() + " not in [5,10]", s.length() >= 5 && s.length() <= 10);
            for (char c : s.toCharArray()) {
                // printable ASCII range 32 (space) to 126 (~)
                assertTrue("Character out of printable range: " + (int) c, c >= 32 && c <= 126);
            }
        }

        // -----------------------------------------------------------------
        // 2. Fixed length: when minLen == maxLen the result length must equal that value.
        // -----------------------------------------------------------------
        Random fixedRand = new Random(9876L);
        String fixed = StringUtilities.getRandomString(fixedRand, 8, 8);
        assertNotNull("Fixed‑length string must not be null", fixed);
        assertEquals("Fixed‑length string should have length 8", 8, fixed.length());

        // -----------------------------------------------------------------
        // 3. Determinism with a known seed: two Random instances seeded identically
        //    must produce the same string when the method is invoked with the same
        //    parameters.
        // -----------------------------------------------------------------
        Random seedA = new Random(42L);
        String first = StringUtilities.getRandomString(seedA, 6, 6);

        Random seedB = new Random(42L);
        String second = StringUtilities.getRandomString(seedB, 6, 6);

        assertEquals("Strings generated with identical seeds must be equal", first, second);

        // -----------------------------------------------------------------
        // 4. Zero‑length strings: when both bounds are zero the method should return
        //    an empty string (not null).
        // -----------------------------------------------------------------
        Random zeroRand = new Random(0L);
        String empty = StringUtilities.getRandomString(zeroRand, 0, 0);
        assertNotNull("Empty string must not be null", empty);
        assertEquals("String length should be zero when minLen and maxLen are zero", 0, empty.length());
    }
}
