package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_maximum_2_SBDTest {

    @Test
    public void testMaximum() {
        // Typical case with mixed values
        assertEquals(9L, MathUtilities.maximum(new long[]{5, 2, 9, -3, 7}));

        // Single‑element array
        assertEquals(42L, MathUtilities.maximum(new long[]{42}));

        // All negative values
        assertEquals(-5L, MathUtilities.maximum(new long[]{-10, -5, -20}));

        // Maximum at the first position
        assertEquals(100L, MathUtilities.maximum(new long[]{100, 1, 2}));

        // Maximum at the last position
        assertEquals(100L, MathUtilities.maximum(new long[]{1, 2, 3, 100}));

        // Empty array should trigger an exception (method accesses values[0] without a guard)
        try {
            MathUtilities.maximum(new long[]{});
            fail("Expected ArrayIndexOutOfBoundsException for empty array");
        } catch (ArrayIndexOutOfBoundsException e) {
            // Expected exception
        }
    }
}
