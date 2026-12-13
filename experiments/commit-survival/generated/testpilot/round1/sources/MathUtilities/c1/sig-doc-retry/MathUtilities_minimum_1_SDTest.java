package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_minimum_1_SDTest {

    @Test
    public void testMinimum() {
        // Typical case with mixed values
        assertEquals(1L, MathUtilities.minimum(5L, 3L, 1L, 4L, 2L));

        // Includes negative numbers
        assertEquals(-10L, MathUtilities.minimum(0L, -10L, 5L, -3L));

        // Single element array
        assertEquals(42L, MathUtilities.minimum(42L));

        // All elements equal
        assertEquals(7L, MathUtilities.minimum(7L, 7L, 7L));

        // Very large and very small values
        assertEquals(Long.MIN_VALUE, MathUtilities.minimum(Long.MAX_VALUE, Long.MIN_VALUE, 0L));

        // Empty input should throw IllegalArgumentException (as per typical contract)
        try {
            // Pass an explicit empty long array to avoid ambiguous overload resolution
            MathUtilities.minimum(new long[0]);
            fail("Expected IllegalArgumentException for empty input");
        } catch (IllegalArgumentException expected) {
            // Expected exception
        }
    }
}
