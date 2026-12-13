package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_minimum_3_SDTest {

    @Test
    public void testMinimum() {
        // Typical case with mixed positive and negative numbers
        double[] mixed = {3.5, -1.2, 0.0, 4.4};
        double minMixed = MathUtilities.minimum(mixed);
        assertEquals("Minimum of mixed array should be -1.2", -1.2, minMixed, 1e-12);

        // Single‑element array – the element itself is the minimum
        double[] single = {42.0};
        double minSingle = MathUtilities.minimum(single);
        assertEquals("Minimum of single‑element array should be the element itself", 42.0, minSingle, 0.0);

        // Array containing extreme values
        double[] extremes = {Double.MAX_VALUE, Double.MIN_VALUE, -Double.MAX_VALUE, 0.0};
        double minExtremes = MathUtilities.minimum(extremes);
        assertEquals("Minimum of extremes array should be -Double.MAX_VALUE", -Double.MAX_VALUE, minExtremes, 1e-12);
    }
}
