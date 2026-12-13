package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_maximum_4_STest {

    @Test
    public void testMaximum() {
        // Typical mixed values
        double[] mixed = {1.2, 3.4, -5.6, 2.2};
        assertEquals(3.4, MathUtilities.maximum(mixed), 0.0);

        // Single element array
        double[] single = {42.0};
        assertEquals(42.0, MathUtilities.maximum(single), 0.0);

        // All negative values
        double[] allNegative = {-10.0, -1.0, -5.0};
        assertEquals(-1.0, MathUtilities.maximum(allNegative), 0.0);

        // Contains infinities
        double[] infinities = {Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, 0.0};
        assertEquals(Double.POSITIVE_INFINITY, MathUtilities.maximum(infinities), 0.0);

        // Contains NaN – the result should be NaN (consistent with Math.max behavior)
        double[] withNaN = {Double.NaN, 1.0, 2.0};
        double result = MathUtilities.maximum(withNaN);
        assertTrue("Result should be NaN when array contains NaN", Double.isNaN(result));
    }
}
