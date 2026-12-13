package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_maximum_2_SBDTest {

    @Test
    public void testMaximum() {
        // Typical case with mixed values
        long[] mixed = {1L, 5L, 3L, 9L, 2L};
        assertEquals(9L, MathUtilities.maximum(mixed));

        // All negative values – the "maximum" is the least negative
        long[] negatives = {-10L, -5L, -20L, -3L};
        assertEquals(-3L, MathUtilities.maximum(negatives));

        // Single‑element array – should return that element
        long[] single = {42L};
        assertEquals(42L, MathUtilities.maximum(single));

        // Presence of Long.MAX_VALUE – should be returned as the maximum
        long[] withMax = {Long.MAX_VALUE, 0L, -1L};
        assertEquals(Long.MAX_VALUE, MathUtilities.maximum(withMax));

        // Empty array – the implementation accesses values[0] and thus throws
        try {
            MathUtilities.maximum(new long[0]);
            fail("Expected ArrayIndexOutOfBoundsException for empty array");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // Expected exception – test passes
        }
    }
}
