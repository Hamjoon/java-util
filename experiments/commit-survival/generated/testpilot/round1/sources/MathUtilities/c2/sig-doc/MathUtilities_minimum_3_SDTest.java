package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_minimum_3_SDTest {

    @Test
    public void testMinimum() {
        // Typical case: mixed positive, negative and zero values
        double[] values = {3.5, -2.0, 7.1, 0.0, 4.4};
        double min = MathUtilities.minimum(values);
        assertEquals("The minimum of the array should be -2.0", -2.0, min, 0.0);

        // Edge case: all equal values
        double[] equalValues = {5.5, 5.5, 5.5};
        assertEquals("When all elements are equal, the minimum should be that value",
                5.5, MathUtilities.minimum(equalValues), 0.0);

        // Edge case: single element array
        double[] single = {42.0};
        assertEquals("The minimum of a single‑element array should be that element",
                42.0, MathUtilities.minimum(single), 0.0);
    }
}
