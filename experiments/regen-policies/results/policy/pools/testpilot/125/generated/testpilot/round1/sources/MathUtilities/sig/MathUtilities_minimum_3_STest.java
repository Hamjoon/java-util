package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_minimum_3_STest {

    @Test
    public void testMinimum() {
        // Simple mixed values
        double[] mixed = {5.2, -3.1, 0.0, 2.5};
        double minMixed = MathUtilities.minimum(mixed);
        assertEquals(-3.1, minMixed, 1e-9);

        // Include infinities – the smallest should be NEGATIVE_INFINITY
        double[] infinities = {Double.POSITIVE_INFINITY, 100.0, Double.NEGATIVE_INFINITY, 0.0};
        double minInfinities = MathUtilities.minimum(infinities);
        assertEquals(Double.NEGATIVE_INFINITY, minInfinities, 0.0);
    }
}
