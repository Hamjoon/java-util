package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_minimum_3_SUTest {

    @Test
    public void testMinimum() {
        // Normal case: array with mixed positive and negative values
        double[] values = {3.0, 1.5, -4.2, 0.0};
        double expected = -4.2;
        double actual = MathUtilities.minimum(values);
        assertEquals("The minimum of the array should be -4.2", expected, actual, 1e-12);

        // Edge case: null array should result in NullPointerException (as per current implementation)
        try {
            MathUtilities.minimum((double[]) null);
            fail("Expected NullPointerException when passing null array");
        } catch (NullPointerException e) {
            // Expected exception – test passes
        }
    }
}
