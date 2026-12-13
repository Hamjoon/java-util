package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_maximum_4_SBUTest {

    @Test
    public void testMaximum() {
        // Typical case with mixed positive and negative numbers
        double[] mixed = {1.0, 5.0, 3.2, -2.0};
        assertEquals(5.0, MathUtilities.maximum(mixed), 0.0);

        // All negative numbers – the "maximum" is the least negative
        double[] allNegative = {-10.5, -3.2, -7.0};
        assertEquals(-3.2, MathUtilities.maximum(allNegative), 0.0);

        // Single‑element array – should return that element unchanged
        double[] single = {42.0};
        assertEquals(42.0, MathUtilities.maximum(single), 0.0);

        // Presence of positive and negative infinity – positive infinity wins
        double[] infinities = {Double.NEGATIVE_INFINITY, 100.0, Double.POSITIVE_INFINITY};
        assertEquals(Double.POSITIVE_INFINITY, MathUtilities.maximum(infinities), 0.0);

        // Array containing NaN – per Math.max semantics the result propagates NaN
        double[] withNaN = {Double.NaN, 2.0, 3.0};
        double resultNaN = MathUtilities.maximum(withNaN);
        assertTrue("Result should be NaN when any element is NaN", Double.isNaN(resultNaN));

        // Empty array – the implementation accesses values[0] and should throw
        try {
            MathUtilities.maximum(new double[0]);
            fail("Expected ArrayIndexOutOfBoundsException for empty array");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // expected exception
        }
    }
}
