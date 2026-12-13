package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_minimum_1_SBDTest {

    @Test
    public void testMinimum() {
        // Typical mixed values
        long[] mixed = {5L, 2L, 9L, -3L, 7L};
        assertEquals(-3L, MathUtilities.minimum(mixed));

        // Single element array
        long[] single = {42L};
        assertEquals(42L, MathUtilities.minimum(single));

        // All elements equal
        long[] equal = {10L, 10L, 10L};
        assertEquals(10L, MathUtilities.minimum(equal));

        // Include extreme long values
        long[] extremes = {Long.MAX_VALUE, Long.MIN_VALUE, 0L};
        assertEquals(Long.MIN_VALUE, MathUtilities.minimum(extremes));

        // Empty array should result in an ArrayIndexOutOfBoundsException
        try {
            MathUtilities.minimum(new long[0]);
            fail("Expected ArrayIndexOutOfBoundsException for empty array");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // Expected exception – test passes
        }
    }
}
