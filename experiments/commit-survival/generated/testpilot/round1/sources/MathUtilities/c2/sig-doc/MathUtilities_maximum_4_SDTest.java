package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_maximum_4_SDTest {

    @Test
    public void testMaximum() {
        // Typical case with mixed positive and negative numbers
        double[] mixed = { -3.5, 0.0, 2.2, 7.8, -1.1 };
        double maxMixed = MathUtilities.maximum(mixed);
        assertEquals("Maximum of mixed array should be 7.8", 7.8, maxMixed, 0.0);

        // All negative numbers – the least negative (closest to zero) is the maximum
        double[] allNeg = { -10.0, -5.5, -3.3, -8.8 };
        double maxAllNeg = MathUtilities.maximum(allNeg);
        assertEquals("Maximum of all‑negative array should be -3.3", -3.3, maxAllNeg, 0.0);

        // Single‑element array – should return that element
        double[] single = { 42.42 };
        double maxSingle = MathUtilities.maximum(single);
        assertEquals("Maximum of single‑element array should be the element itself", 42.42, maxSingle, 0.0);

        // Array containing NaN – per Java's Double.compare rules, NaN is considered greater,
        // but many utility methods ignore NaN. Here we assert that the method returns NaN
        // when any element is NaN (the most defensive expectation).
        double[] withNaN = { 1.0, Double.NaN, 3.0 };
        double maxWithNaN = MathUtilities.maximum(withNaN);
        assertTrue("Maximum should be NaN when array contains NaN", Double.isNaN(maxWithNaN));
    }
}
