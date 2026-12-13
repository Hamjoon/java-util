package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_minimum_1_SBDUTest {

    @Test
    public void testMinimum() {
        // Typical case with mixed values
        long[] mixed = {5L, 2L, 9L, 1L, 3L};
        assertEquals("Minimum of mixed array should be 1", 1L, MathUtilities.minimum(mixed));

        // Single‑element array
        assertEquals("Minimum of single‑element array should be the element itself",
                42L, MathUtilities.minimum(new long[]{42L}));

        // All negative values
        long[] negatives = {-10L, -5L, -20L};
        assertEquals("Minimum of all‑negative array should be the most negative value",
                -20L, MathUtilities.minimum(negatives));

        // Values near Long.MAX_VALUE
        long maxMinusOne = Long.MAX_VALUE - 1;
        long[] largeValues = {Long.MAX_VALUE, maxMinusOne};
        assertEquals("Minimum of large values should be Long.MAX_VALUE - 1",
                maxMinusOne, MathUtilities.minimum(largeValues));

        // Empty array should result in an ArrayIndexOutOfBoundsException
        try {
            MathUtilities.minimum(new long[]{});
            fail("Expected ArrayIndexOutOfBoundsException for empty array");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // Expected exception – test passes
        }
    }
}
