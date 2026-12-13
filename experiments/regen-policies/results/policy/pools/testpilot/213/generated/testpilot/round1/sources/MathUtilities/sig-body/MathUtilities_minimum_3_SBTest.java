package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_minimum_3_SBTest {

    @Test
    public void testMinimum() {
        // Typical case with mixed positive values
        double[] mixed = {5.2, 3.1, 7.8, 2.0};
        assertEquals(2.0, MathUtilities.minimum(mixed), 0.0);

        // All negative values
        double[] negatives = {-1.5, -3.2, -0.7};
        assertEquals(-3.2, MathUtilities.minimum(negatives), 0.0);

        // Single‑element array
        double[] single = {42.0};
        assertEquals(42.0, MathUtilities.minimum(single), 0.0);

        // Array containing NaN – Math.min propagates NaN, so result should be NaN
        double[] withNaN = {Double.NaN, 1.0, 2.0};
        assertTrue(Double.isNaN(MathUtilities.minimum(withNaN)));

        // Empty array – the implementation accesses values[0] and should throw
        try {
            MathUtilities.minimum(new double[0]);
            fail("Expected ArrayIndexOutOfBoundsException for empty array");
        } catch (ArrayIndexOutOfBoundsException ignored) {
            // Expected exception
        }
    }
}
