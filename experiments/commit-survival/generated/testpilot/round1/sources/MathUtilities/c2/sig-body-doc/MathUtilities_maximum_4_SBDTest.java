package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_maximum_4_SBDTest {

    @Test
    public void testMaximum() {
        // Typical case with mixed positive, negative and zero values
        double[] mixed = {1.2, 3.4, 2.5, -0.1, 0.0};
        double maxMixed = MathUtilities.maximum(mixed);
        assertEquals(3.4, maxMixed, 1e-9);

        // Single‑element array should return that element
        double[] single = {42.0};
        assertEquals(42.0, MathUtilities.maximum(single), 0.0);

        // All negative values – the least negative (closest to zero) is the maximum
        double[] negatives = {-5.0, -2.0, -9.0, -2.0};
        assertEquals(-2.0, MathUtilities.maximum(negatives), 0.0);

        // Presence of NaN – Math.max propagates NaN, so the result should be NaN
        double[] withNaN = {Double.NaN, 1.0, 2.0};
        double maxWithNaN = MathUtilities.maximum(withNaN);
        assertTrue(Double.isNaN(maxWithNaN));

        // All equal values – result should be that same value
        double[] equal = {5.5, 5.5, 5.5};
        assertEquals(5.5, MathUtilities.maximum(equal), 0.0);
    }
}
