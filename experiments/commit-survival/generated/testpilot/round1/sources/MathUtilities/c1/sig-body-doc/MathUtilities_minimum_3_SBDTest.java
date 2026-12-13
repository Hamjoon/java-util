package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_minimum_3_SBDTest {

    @Test
    public void testMinimum() {
        // Typical case
        double[] typical = {5.2, 3.1, 7.8, 2.0, 4.5};
        assertEquals(2.0, MathUtilities.minimum(typical), 0.0);

        // All negative values
        double[] negatives = {-1.0, -5.5, -3.3};
        assertEquals(-5.5, MathUtilities.minimum(negatives), 0.0);

        // Single‑element array
        double[] single = {42.0};
        assertEquals(42.0, MathUtilities.minimum(single), 0.0);

        // Presence of NaN – Math.min propagates NaN, so result should be NaN
        double[] withNaN = {Double.NaN, 1.0, 2.0};
        double nanResult = MathUtilities.minimum(withNaN);
        assertTrue(Double.isNaN(nanResult));

        // Empty array – method accesses values[0] and should throw ArrayIndexOutOfBoundsException
        try {
            MathUtilities.minimum(new double[0]);
            fail("Expected ArrayIndexOutOfBoundsException for empty array");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // expected exception
        }
    }
}
