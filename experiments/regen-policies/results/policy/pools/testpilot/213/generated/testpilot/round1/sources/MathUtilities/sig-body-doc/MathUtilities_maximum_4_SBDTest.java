package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_maximum_4_SBDTest {

    @Test
    public void testMaximum() {
        // Typical case with mixed positive numbers
        double[] mixed = {1.2, 3.4, 2.2, 3.4};
        assertEquals(3.4, MathUtilities.maximum(mixed), 0.0);

        // All negative numbers
        double[] negatives = {-5.0, -2.0, -9.0, -2.0};
        assertEquals(-2.0, MathUtilities.maximum(negatives), 0.0);

        // Single‑element array
        double[] single = {0.0};
        assertEquals(0.0, MathUtilities.maximum(single), 0.0);

        // Array containing extreme values
        double[] extremes = {Double.NEGATIVE_INFINITY, -100.0, Double.MAX_VALUE};
        assertEquals(Double.MAX_VALUE, MathUtilities.maximum(extremes), 0.0);

        // Empty array should trigger an ArrayIndexOutOfBoundsException
        try {
            MathUtilities.maximum(new double[0]);
            fail("Expected ArrayIndexOutOfBoundsException for empty array");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // exception is expected – test passes
        }
    }
}
