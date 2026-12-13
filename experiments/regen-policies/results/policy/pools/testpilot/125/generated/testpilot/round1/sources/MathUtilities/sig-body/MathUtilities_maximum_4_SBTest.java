package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_maximum_4_SBTest {

    @Test
    public void testMaximum() {
        // Typical case with several positive numbers
        double[] values1 = {1.2, 3.4, 2.2, 5.0};
        assertEquals(5.0, MathUtilities.maximum(values1), 0.0);

        // All negative numbers – the “maximum” is the least negative
        double[] values2 = {-10.0, -3.5, -7.2};
        assertEquals(-3.5, MathUtilities.maximum(values2), 0.0);

        // Single‑element array – should return that element unchanged
        double[] values3 = {42.0};
        assertEquals(42.0, MathUtilities.maximum(values3), 0.0);

        // Array containing NaN – Math.max propagates NaN, so result must be NaN
        double[] values4 = {1.0, Double.NaN, 2.0};
        double resultNaN = MathUtilities.maximum(values4);
        assertTrue(Double.isNaN(resultNaN));

        // Empty array – the implementation accesses values[0] and should throw
        try {
            MathUtilities.maximum(new double[0]);
            fail("Expected ArrayIndexOutOfBoundsException for empty array");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // expected exception
        }
    }
}
