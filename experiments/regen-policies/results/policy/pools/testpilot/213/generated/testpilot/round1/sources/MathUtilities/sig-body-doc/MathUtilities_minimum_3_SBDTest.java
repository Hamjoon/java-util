package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_minimum_3_SBDTest {

    @Test
    public void testMinimum() {
        // Typical case with mixed positive and negative numbers
        double[] mixed = {5.2, -3.1, 0.0, 7.8};
        double mixedResult = MathUtilities.minimum(mixed);
        assertEquals(-3.1, mixedResult, 1e-9);

        // Single‑element array – the element itself should be returned
        double[] single = {42.0};
        double singleResult = MathUtilities.minimum(single);
        assertEquals(42.0, singleResult, 0.0);

        // Array containing NaN – Math.min propagates NaN, so the result should be NaN
        double[] withNaN = {Double.NaN, 1.0, -2.0};
        double nanResult = MathUtilities.minimum(withNaN);
        assertTrue(Double.isNaN(nanResult));

        // Empty array – the implementation accesses values[0] and should throw
        try {
            MathUtilities.minimum(new double[]{});
            fail("Expected ArrayIndexOutOfBoundsException for empty input array");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // expected exception
        }
    }
}
