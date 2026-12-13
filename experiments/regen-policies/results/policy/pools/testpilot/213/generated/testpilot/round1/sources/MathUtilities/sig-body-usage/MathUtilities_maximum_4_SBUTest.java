package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_maximum_4_SBUTest {

    @Test
    public void testMaximum() {
        // Typical case with mixed positive and negative values
        double[] mixed = {1.5, 3.2, -4.0, 2.0};
        assertEquals(3.2, MathUtilities.maximum(mixed), 0.0);

        // Single‑element array should return that element
        double[] single = {42.0};
        assertEquals(42.0, MathUtilities.maximum(single), 0.0);

        // Presence of NaN should propagate NaN (Math.max returns NaN if either argument is NaN)
        double[] withNaN = {Double.NaN, 5.0, -1.0};
        assertTrue(Double.isNaN(MathUtilities.maximum(withNaN)));

        // Positive infinity should dominate any finite number
        double[] withPosInf = {1.0, Double.POSITIVE_INFINITY, 100.0};
        assertEquals(Double.POSITIVE_INFINITY, MathUtilities.maximum(withPosInf), 0.0);

        // Negative infinity should be ignored when a larger finite value exists
        double[] withNegInf = {Double.NEGATIVE_INFINITY, -100.0};
        assertEquals(-100.0, MathUtilities.maximum(withNegInf), 0.0);
    }
}
