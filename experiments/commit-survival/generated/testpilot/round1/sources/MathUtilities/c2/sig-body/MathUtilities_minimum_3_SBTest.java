package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class MathUtilities_minimum_3_SBTest {

    @Test
    public void testMinimum() {
        // Normal case – mixed positive numbers
        double[] mixed = {5.2, 3.1, 7.8, 2.0};
        assertEquals(2.0, MathUtilities.minimum(mixed), 0.0);

        // Negative numbers – the smallest (most negative) should be returned
        double[] negatives = {-1.5, -3.2, 0.0, -2.2};
        assertEquals(-3.2, MathUtilities.minimum(negatives), 0.0);

        // Single‑element array – should return that element unchanged
        double[] single = {42.0};
        assertEquals(42.0, MathUtilities.minimum(single), 0.0);

        // Array containing NaN – Math.min propagates NaN, so result must be NaN
        double[] withNaN = {1.0, Double.NaN, 2.0};
        double nanResult = MathUtilities.minimum(withNaN);
        assertTrue("Result should be NaN when any element is NaN", Double.isNaN(nanResult));

        // Empty array – the implementation accesses values[0] and should throw
        try {
            MathUtilities.minimum(new double[0]);
            fail("Expected ArrayIndexOutOfBoundsException for empty array");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // expected exception
        }
    }
}
