package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_maximum_4_SDUTest {

    @Test
    public void testMaximum() {
        // Typical case with mixed positive, negative and zero values
        double[] mixed = { -2.5, 0.0, 3.14, 2.71 };
        double maxMixed = MathUtilities.maximum(mixed);
        assertEquals("Maximum of mixed array should be 3.14", 3.14, maxMixed, 1e-9);

        // Single‑element array – should return that element
        double[] single = { 42.0 };
        double maxSingle = MathUtilities.maximum(single);
        assertEquals("Maximum of single‑element array should be the element itself", 42.0, maxSingle, 0.0);

        // Array containing NaN – the result should be NaN (consistent with Math.max behavior)
        double[] withNaN = { 1.0, Double.NaN, 5.0 };
        double maxWithNaN = MathUtilities.maximum(withNaN);
        assertTrue("Maximum of array containing NaN should be NaN", Double.isNaN(maxWithNaN));
    }
}
