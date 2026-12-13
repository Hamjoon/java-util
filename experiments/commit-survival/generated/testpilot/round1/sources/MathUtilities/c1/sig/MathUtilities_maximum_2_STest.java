package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_maximum_2_STest {

    @Test
    public void testMaximum() {
        // Typical case with mixed values, including duplicates
        long[] mixed = {5L, -3L, 12L, 0L, 12L};
        assertEquals(12L, MathUtilities.maximum(mixed));

        // Single‑element array
        assertEquals(42L, MathUtilities.maximum(new long[]{42L}));

        // All negative values – the “maximum” is the least negative number
        long[] allNeg = {-5L, -10L, -1L, -7L};
        assertEquals(-1L, MathUtilities.maximum(allNeg));

        // Empty array – expect an IllegalArgumentException (or any RuntimeException)
        try {
            MathUtilities.maximum(new long[]{});
            fail("Expected an exception for empty input");
        } catch (RuntimeException ignored) {
            // Expected path – the exact exception type is implementation‑dependent
        }

        // Null argument – also expect a RuntimeException
        try {
            MathUtilities.maximum((long[]) null);
            fail("Expected an exception for null input");
        } catch (RuntimeException ignored) {
            // Expected path
        }
    }
}
