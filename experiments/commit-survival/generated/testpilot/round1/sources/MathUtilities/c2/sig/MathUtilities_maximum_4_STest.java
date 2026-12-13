package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_maximum_4_STest {

    @Test
    public void testMaximum() {
        // Normal case with mixed positive numbers
        double[] values1 = {1.0, 3.5, 2.2};
        assertEquals(3.5, MathUtilities.maximum(values1), 0.0);

        // All negative numbers – the least negative is the maximum
        double[] values2 = {-5.0, -2.0, -10.0};
        assertEquals(-2.0, MathUtilities.maximum(values2), 0.0);

        // Presence of infinities – positive infinity should dominate
        double[] values3 = {Double.NEGATIVE_INFINITY, 0.0, Double.POSITIVE_INFINITY};
        assertEquals(Double.POSITIVE_INFINITY, MathUtilities.maximum(values3), 0.0);

        // Single‑element array – should return that element unchanged
        double[] values4 = {42.0};
        assertEquals(42.0, MathUtilities.maximum(values4), 0.0);

        // Null argument – the method is expected to throw a NullPointerException
        try {
            MathUtilities.maximum((double[]) null);
            fail("Expected NullPointerException when passing null array");
        } catch (NullPointerException expected) {
            // test passes
        }
    }
}
