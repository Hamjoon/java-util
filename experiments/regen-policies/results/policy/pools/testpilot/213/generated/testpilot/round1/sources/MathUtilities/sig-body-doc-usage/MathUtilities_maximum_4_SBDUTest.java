package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_maximum_4_SBDUTest {

    @Test
    public void testMaximum() {
        // Typical case with mixed positive and negative numbers
        double[] mixed = {1.2, 3.4, 2.2, -5.0};
        assertEquals("Maximum of mixed array should be 3.4", 3.4, MathUtilities.maximum(mixed), 0.0);

        // Single‑element array – the element itself is the maximum
        double[] single = {42.0};
        assertEquals("Maximum of single‑element array should be the element itself", 42.0, MathUtilities.maximum(single), 0.0);

        // Array containing NaN – Math.max propagates NaN, so result must be NaN
        double[] withNaN = {Double.NaN, 5.0, -1.0};
        assertTrue("Maximum containing NaN should be NaN", Double.isNaN(MathUtilities.maximum(withNaN)));

        // Empty array – the implementation accesses values[0] and should throw
        try {
            MathUtilities.maximum(new double[0]);
            fail("Expected ArrayIndexOutOfBoundsException for empty array");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // Expected exception – test passes
        }
    }
}
