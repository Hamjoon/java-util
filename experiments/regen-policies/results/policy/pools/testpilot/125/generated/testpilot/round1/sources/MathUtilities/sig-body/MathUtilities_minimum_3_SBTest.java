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
        // Typical case with positive, negative and zero values
        double[] mixed = {5.2, -3.1, 0.0, 7.8};
        double mixedResult = MathUtilities.minimum(mixed);
        assertEquals(-3.1, mixedResult, 1e-9);

        // Single‑element array should return that element
        double[] single = {42.0};
        assertEquals(42.0, MathUtilities.minimum(single), 0.0);

        // Presence of NaN propagates – Math.min returns NaN if either argument is NaN
        double[] withNaN = {1.0, Double.NaN, 2.0};
        double nanResult = MathUtilities.minimum(withNaN);
        assertTrue(Double.isNaN(nanResult));

        // Empty array should throw an ArrayIndexOutOfBoundsException (first element access)
        try {
            MathUtilities.minimum(new double[0]);
            fail("Expected ArrayIndexOutOfBoundsException for empty array");
        } catch (ArrayIndexOutOfBoundsException e) {
            // Expected exception
        }
    }
}
