package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class MathUtilities_minimum_3_SBDUTest {

    @Test
    public void testMinimum() {
        // Typical unsorted array with positive, negative and zero values
        double[] mixed = {5.5, -2.2, 3.3, 0.0, 7.7};
        double mixedResult = MathUtilities.minimum(mixed);
        assertEquals("Minimum of mixed array should be -2.2", -2.2, mixedResult, 1e-9);

        // Single‑element array should return that element unchanged
        double[] single = {42.0};
        double singleResult = MathUtilities.minimum(single);
        assertEquals("Minimum of single‑element array should be the element itself", 42.0, singleResult, 0.0);

        // Array containing NaN should propagate NaN according to Math.min semantics
        double[] withNaN = {Double.NaN, 1.0, -5.0};
        double nanResult = MathUtilities.minimum(withNaN);
        assertTrue("Minimum with NaN should be NaN", Double.isNaN(nanResult));
    }
}
