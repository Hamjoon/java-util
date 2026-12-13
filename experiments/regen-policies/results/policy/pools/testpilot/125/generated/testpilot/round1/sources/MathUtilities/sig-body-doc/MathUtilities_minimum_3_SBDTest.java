package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_minimum_3_SBDTest {

    @Test
    public void testMinimum() {
        // Typical case with mixed positive values
        double[] values1 = {5.2, 3.1, 7.8, 2.0};
        assertEquals(2.0, MathUtilities.minimum(values1), 0.0);

        // All negative values
        double[] values2 = {-1.5, -3.4, -2.2};
        assertEquals(-3.4, MathUtilities.minimum(values2), 0.0);

        // Single‑element array
        double[] values3 = {42.0};
        assertEquals(42.0, MathUtilities.minimum(values3), 0.0);

        // Array containing NaN – result should be NaN according to Math.min semantics
        double[] values4 = {Double.NaN, 1.0, 2.0};
        assertTrue(Double.isNaN(MathUtilities.minimum(values4)));

        // Array containing positive infinity – minimum should ignore it
        double[] values5 = {Double.POSITIVE_INFINITY, 100.0, 200.0};
        assertEquals(100.0, MathUtilities.minimum(values5), 0.0);
    }
}
