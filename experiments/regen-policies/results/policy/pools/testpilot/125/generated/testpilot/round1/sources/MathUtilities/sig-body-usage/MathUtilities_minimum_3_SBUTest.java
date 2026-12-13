package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_minimum_3_SBUTest {

    @Test
    public void testMinimum() {
        // Typical case with mixed positive, negative and decimal values
        double[] mixed = {5.5, 2.2, 9.9, -1.0, 3.3};
        double resultMixed = MathUtilities.minimum(mixed);
        assertEquals("Minimum of mixed array should be -1.0", -1.0, resultMixed, 0.0);

        // Single‑element array should return that element unchanged
        double[] single = {42.42};
        double resultSingle = MathUtilities.minimum(single);
        assertEquals("Minimum of single‑element array should be the element itself", 42.42, resultSingle, 0.0);

        // Array containing NaN – Math.min propagates NaN, so the result should be NaN
        double[] withNaN = {Double.NaN, 1.0, -5.0};
        double resultNaN = MathUtilities.minimum(withNaN);
        assertTrue("Result should be NaN when any element is NaN", Double.isNaN(resultNaN));

        // Empty array – the implementation accesses values[0] and will throw
        // ArrayIndexOutOfBoundsException. Verify that this exception is thrown.
        try {
            MathUtilities.minimum(new double[0]);
            fail("Expected ArrayIndexOutOfBoundsException for empty array");
        } catch (ArrayIndexOutOfBoundsException e) {
            // expected – test passes
        }
    }
}
