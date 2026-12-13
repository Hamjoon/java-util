package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_minimum_3_STest {

    @Test
    public void testMinimum() {
        // Typical mixed values
        double[] mixed = {5.2, -3.1, 0.0, 2.5};
        double mixedResult = MathUtilities.minimum(mixed);
        assertEquals(-3.1, mixedResult, 1e-9);

        // Single‑element array should return that element
        double[] single = {42.0};
        double singleResult = MathUtilities.minimum(single);
        assertEquals(42.0, singleResult, 0.0);

        // All positive values – the smallest is the first one
        double[] positives = {10.0, 20.0, 30.0};
        double positivesResult = MathUtilities.minimum(positives);
        assertEquals(10.0, positivesResult, 0.0);
    }
}
