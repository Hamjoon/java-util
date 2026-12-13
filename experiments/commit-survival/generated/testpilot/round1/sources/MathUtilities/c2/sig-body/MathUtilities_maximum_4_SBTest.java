package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class MathUtilities_maximum_4_SBTest {

    @Test
    public void testMaximum() {
        // Normal case with mixed positive numbers
        double[] mixed = {1.2, 3.4, 2.2};
        assertEquals(3.4, MathUtilities.maximum(mixed), 0.0);

        // All negative numbers – the least negative (closest to zero) should be returned
        double[] negatives = {-5.0, -2.0, -10.0};
        assertEquals(-2.0, MathUtilities.maximum(negatives), 0.0);

        // Single‑element array – should return that element unchanged
        double[] single = {7.0};
        assertEquals(7.0, MathUtilities.maximum(single), 0.0);

        // Array containing NaN – Math.max propagates NaN, so result should be NaN
        double[] withNaN = {Double.NaN, 5.0, 3.0};
        double resultWithNaN = MathUtilities.maximum(withNaN);
        assertTrue("Result should be NaN when any element is NaN", Double.isNaN(resultWithNaN));

        // Empty array – the implementation accesses values[0] and should throw
        double[] empty = {};
        try {
            MathUtilities.maximum(empty);
            fail("Expected ArrayIndexOutOfBoundsException for empty array");
        } catch (ArrayIndexOutOfBoundsException e) {
            // expected exception
        }
    }
}
