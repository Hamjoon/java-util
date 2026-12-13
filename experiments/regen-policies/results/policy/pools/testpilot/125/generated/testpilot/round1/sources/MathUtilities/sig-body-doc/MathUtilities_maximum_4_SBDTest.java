package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_maximum_4_SBDTest {

    @Test
    public void testMaximum() {
        // Typical mixed values
        double[] mixed = {1.5, -2.3, 7.0, 4.4};
        assertEquals("Maximum of mixed array should be 7.0", 7.0, MathUtilities.maximum(mixed), 0.0);

        // All negative values
        double[] allNeg = {-5.0, -1.2, -9.3};
        assertEquals("Maximum of all‑negative array should be -1.2", -1.2, MathUtilities.maximum(allNeg), 0.0);

        // Single‑element array
        double[] single = {42.0};
        assertEquals("Maximum of single‑element array should be the element itself", 42.0, MathUtilities.maximum(single), 0.0);

        // Array containing NaN – result should be NaN according to Math.max semantics
        double[] withNaN = {Double.NaN, 3.0, 5.0};
        assertTrue("Maximum of array containing NaN should be NaN", Double.isNaN(MathUtilities.maximum(withNaN)));
    }
}
