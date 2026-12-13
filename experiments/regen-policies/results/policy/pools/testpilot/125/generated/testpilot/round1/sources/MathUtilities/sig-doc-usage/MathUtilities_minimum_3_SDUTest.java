package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_minimum_3_SDUTest {

    @Test
    public void testMinimum() {
        // Typical case with mixed positive, negative and zero values
        double[] mixed = {5.5, -2.2, 3.3, 0.0};
        double minMixed = MathUtilities.minimum(mixed);
        assertEquals(-2.2, minMixed, 1e-9);

        // Single‑element array should return that element
        double[] single = {42.0};
        double minSingle = MathUtilities.minimum(single);
        assertEquals(42.0, minSingle, 0.0);

        // Array containing POSITIVE_INFINITY should ignore it when a smaller finite value exists
        double[] withInfinity = {Double.POSITIVE_INFINITY, 100.0, -50.0};
        double minInfinity = MathUtilities.minimum(withInfinity);
        assertEquals(-50.0, minInfinity, 0.0);

        // Array containing NaN – the contract of MathUtilities.minimum is to propagate NaN,
        // so the result should be NaN
        double[] withNaN = {Double.NaN, 1.0, 2.0};
        double minNaN = MathUtilities.minimum(withNaN);
        assertTrue(Double.isNaN(minNaN));
    }
}
