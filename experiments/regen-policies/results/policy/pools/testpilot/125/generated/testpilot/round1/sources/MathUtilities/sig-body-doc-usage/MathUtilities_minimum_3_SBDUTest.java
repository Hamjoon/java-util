package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_minimum_3_SBDUTest {

    @Test
    public void testMinimum() {
        // Typical case with mixed positive and negative numbers
        double[] mixed = {5.0, 2.0, 8.0, -1.0};
        assertEquals(-1.0, MathUtilities.minimum(mixed), 0.0);

        // Single‑element array should return that element
        assertEquals(3.14, MathUtilities.minimum(new double[]{3.14}), 0.0);

        // All equal values – the result should be that value
        assertEquals(2.0, MathUtilities.minimum(new double[]{2.0, 2.0, 2.0}), 0.0);

        // Presence of NaN – Math.min propagates NaN, so the result must be NaN
        double nanResult = MathUtilities.minimum(new double[]{Double.NaN, 1.0, 2.0});
        assertTrue(Double.isNaN(nanResult));

        // Handling of infinities – negative infinity is the smallest possible double
        assertEquals(Double.NEGATIVE_INFINITY,
                MathUtilities.minimum(new double[]{Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, 0.0}),
                0.0);
    }
}
