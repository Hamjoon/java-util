package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_maximum_4_SBTest {

    @Test
    public void testMaximum() {
        // Typical case with mixed values
        assertEquals(3.4, MathUtilities.maximum(new double[]{1.2, 3.4, 2.2}), 0.0);

        // All negative values – the least negative is the maximum
        assertEquals(-2.0, MathUtilities.maximum(new double[]{-5.0, -2.0, -10.0}), 0.0);

        // Single‑element array should return that element
        assertEquals(42.0, MathUtilities.maximum(new double[]{42.0}), 0.0);

        // Presence of NaN – Math.max propagates NaN, so the result should be NaN
        double nanResult = MathUtilities.maximum(new double[]{Double.NaN, 5.0});
        assertTrue(Double.isNaN(nanResult));

        // Empty array – the implementation accesses values[0] and should throw
        try {
            MathUtilities.maximum(new double[]{});
            fail("Expected ArrayIndexOutOfBoundsException for empty array");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // Expected exception – test passes
        }
    }
}
