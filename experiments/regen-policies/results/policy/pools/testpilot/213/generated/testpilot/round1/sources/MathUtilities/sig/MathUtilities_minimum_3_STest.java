package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class MathUtilities_minimum_3_STest {

    @Test
    public void testMinimum() {
        // Typical case with mixed positive and negative numbers
        double[] mixed = {3.5, -2.1, 0.0, 7.8};
        assertEquals(-2.1, MathUtilities.minimum(mixed), 0.0);

        // Single‑element array should return that element
        assertEquals(5.0, MathUtilities.minimum(new double[]{5.0}), 0.0);

        // Array containing NaN – most implementations propagate NaN
        double[] withNaN = {Double.NaN, 2.0, -3.0};
        double resultNaN = MathUtilities.minimum(withNaN);
        assertTrue("Result should be NaN when any NaN is present", Double.isNaN(resultNaN));

        // Array with infinities – the smallest value should be -Infinity
        double[] infinities = {Double.POSITIVE_INFINITY, 1.0, Double.NEGATIVE_INFINITY};
        assertEquals(Double.NEGATIVE_INFINITY, MathUtilities.minimum(infinities), 0.0);

        // Empty array – either an IllegalArgumentException is thrown or NaN is returned
        try {
            double emptyResult = MathUtilities.minimum(new double[]{});
            assertTrue("Empty array should return NaN", Double.isNaN(emptyResult));
        } catch (IllegalArgumentException e) {
            // Expected behaviour; test passes
        }
    }
}
