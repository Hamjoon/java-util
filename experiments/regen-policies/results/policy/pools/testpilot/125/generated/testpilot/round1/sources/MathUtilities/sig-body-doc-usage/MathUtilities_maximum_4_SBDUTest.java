package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_maximum_4_SBDUTest {

    @Test
    public void testMaximum() {
        // Typical positive numbers
        double[] positives = {1.0, 5.5, 3.2, 4.8};
        assertEquals(5.5, MathUtilities.maximum(positives), 0.0);

        // Mixed negative numbers
        double[] negatives = {-2.0, -5.0, -1.0, -10.0};
        assertEquals(-1.0, MathUtilities.maximum(negatives), 0.0);

        // Single‑element array
        double[] single = {42.0};
        assertEquals(42.0, MathUtilities.maximum(single), 0.0);

        // Array containing NaN as first element – result should be NaN
        double[] nanFirst = {Double.NaN, 1.0, 2.0};
        assertTrue(Double.isNaN(MathUtilities.maximum(nanFirst)));

        // Array containing NaN later – result should be NaN
        double[] nanLater = {1.0, Double.NaN, 2.0};
        assertTrue(Double.isNaN(MathUtilities.maximum(nanLater)));
    }
}
