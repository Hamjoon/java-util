package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class MathUtilities_maximum_4_SBDTest {

    @Test
    public void testMaximum() {
        // Normal case with mixed positive and negative numbers
        double[] mixed = {1.2, 3.4, -5.6, 2.2};
        assertEquals("Maximum of mixed array should be 3.4", 3.4, MathUtilities.maximum(mixed), 0.0);

        // Single‑element array
        double[] single = {42.0};
        assertEquals("Maximum of single‑element array should be the element itself", 42.0, MathUtilities.maximum(single), 0.0);

        // Array containing NaN – Math.max propagates NaN, so result should be NaN
        double[] withNaN = {Double.NaN, 5.0, -1.0};
        double resultNaN = MathUtilities.maximum(withNaN);
        assertTrue("Maximum should be NaN when any element is NaN", Double.isNaN(resultNaN));

        // Empty array – method accesses values[0] and should throw ArrayIndexOutOfBoundsException
        try {
            MathUtilities.maximum(new double[0]);
            fail("Expected ArrayIndexOutOfBoundsException for empty array");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // Expected exception – test passes
        }
    }
}
