package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_minimum_1_SBUTest {

    @Test
    public void testMinimum() {
        // Typical mixed values
        long[] mixed = {5L, 3L, 9L, -2L, 0L};
        assertEquals(-2L, MathUtilities.minimum(mixed));

        // Single element array
        assertEquals(42L, MathUtilities.minimum(new long[]{42L}));

        // All elements equal
        assertEquals(7L, MathUtilities.minimum(new long[]{7L, 7L, 7L}));

        // Extreme values (Long.MAX_VALUE and Long.MIN_VALUE)
        long[] extremes = {Long.MAX_VALUE, 0L, Long.MIN_VALUE, 123L};
        assertEquals(Long.MIN_VALUE, MathUtilities.minimum(extremes));

        // Empty array should result in an ArrayIndexOutOfBoundsException
        try {
            MathUtilities.minimum(new long[]{});
            fail("Expected ArrayIndexOutOfBoundsException for empty array");
        } catch (ArrayIndexOutOfBoundsException e) {
            // Expected exception
        }
    }
}
