package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_maximum_4_STest {

    @Test
    public void testMaximum() {
        // Typical unsorted array
        double[] mixed = {1.0, 5.5, -2.3, 4.4};
        assertEquals(5.5, MathUtilities.maximum(mixed), 0.0);

        // Single‑element array
        assertEquals(-7.8, MathUtilities.maximum(new double[]{-7.8}), 0.0);

        // Presence of infinities
        assertEquals(Double.POSITIVE_INFINITY,
                MathUtilities.maximum(new double[]{Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, 0.0}),
                0.0);

        // All negative numbers
        assertEquals(-1.1, MathUtilities.maximum(new double[]{-5.0, -1.1, -9.9}), 0.0);

        // Array containing NaN – the result should be NaN (Math.max propagates NaN)
        double nanResult = MathUtilities.maximum(new double[]{Double.NaN, 2.0, 3.0});
        assertTrue(Double.isNaN(nanResult));
    }

    // The current implementation of MathUtilities.maximum throws an
    // ArrayIndexOutOfBoundsException when the input array is empty.
    // This test documents that behaviour.
    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testMaximumEmptyArray() {
        MathUtilities.maximum(new double[]{});
    }
}
