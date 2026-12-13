package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_minimum_3_SDTest {

    @Test
    public void testMinimum() {
        // Typical unsorted array with positive, zero and negative values
        double[] mixed = {5.2, -3.1, 0.0, 7.8, -10.5};
        double minMixed = MathUtilities.minimum(mixed);
        assertEquals("Minimum of mixed array should be -10.5", -10.5, minMixed, 1e-9);

        // Single‑element array – the element itself is the minimum
        double[] single = {42.0};
        double minSingle = MathUtilities.minimum(single);
        assertEquals("Minimum of single‑element array should be the element itself", 42.0, minSingle, 0.0);

        // Already sorted in descending order – the last element is the minimum
        double[] descending = {5.0, 4.0, 3.0, 2.0, 1.0};
        double minDescending = MathUtilities.minimum(descending);
        assertEquals("Minimum of descending array should be the last element", 1.0, minDescending, 0.0);
    }
}
