package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_minimum_3_SDUTest {

    @Test
    public void testMinimum() {
        // Test a typical mixed array
        double[] mixed = {5.5, -2.2, 3.3, 0.0, 7.7};
        double minMixed = MathUtilities.minimum(mixed);
        assertEquals("Minimum of mixed array should be -2.2", -2.2, minMixed, 1e-9);

        // Test an array where the minimum is the first element
        double[] firstIsMin = {-10.0, 0.0, 5.0, 3.0};
        double minFirst = MathUtilities.minimum(firstIsMin);
        assertEquals("Minimum when first element is smallest should be -10.0", -10.0, minFirst, 1e-9);

        // Test an array where the minimum is the last element
        double[] lastIsMin = {8.0, 4.0, 2.0, -1.0};
        double minLast = MathUtilities.minimum(lastIsMin);
        assertEquals("Minimum when last element is smallest should be -1.0", -1.0, minLast, 1e-9);

        // Test a single‑element array (should return that element)
        double[] single = {42.42};
        double minSingle = MathUtilities.minimum(single);
        assertEquals("Minimum of single‑element array should be the element itself", 42.42, minSingle, 1e-9);
    }
}
