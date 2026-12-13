package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_minimum_3_SBUTest {

    @Test
    public void testMinimum() {
        // Typical case with several positive numbers
        double[] values1 = {5.2, 3.1, 4.8, 2.0, 9.9};
        assertEquals(2.0, MathUtilities.minimum(values1), 0.0);

        // Single‑element array – should return that element
        double[] values2 = {7.7};
        assertEquals(7.7, MathUtilities.minimum(values2), 0.0);

        // Array containing negative numbers
        double[] values3 = {-1.5, -3.2, -2.0, 0.0};
        assertEquals(-3.2, MathUtilities.minimum(values3), 0.0);

        // Array that includes NaN – Math.min propagates NaN, so result must be NaN
        double[] values4 = {1.0, Double.NaN, 2.0};
        assertTrue(Double.isNaN(MathUtilities.minimum(values4)));

        // Array with infinities – the smallest value is NEGATIVE_INFINITY
        double[] values5 = {Double.POSITIVE_INFINITY, 100.0, Double.NEGATIVE_INFINITY};
        assertEquals(Double.NEGATIVE_INFINITY, MathUtilities.minimum(values5), 0.0);
    }
}
