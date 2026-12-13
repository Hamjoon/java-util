package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class MathUtilities_maximum_4_SUTest {

    @Test
    public void testMaximum() {
        // Typical values
        double[] typical = { -2.5, 0.0, 3.14, 2.718 };
        double maxTypical = MathUtilities.maximum(typical);
        assertEquals("Maximum of typical array should be 3.14", 3.14, maxTypical, 1e-9);

        // Presence of positive and negative infinity
        double[] infinities = { Double.NEGATIVE_INFINITY, -100.0, Double.POSITIVE_INFINITY };
        double maxInfinity = MathUtilities.maximum(infinities);
        assertTrue("Maximum should be positive infinity when present", Double.isInfinite(maxInfinity) && maxInfinity > 0);

        // Array containing NaN – the contract of Math.max is to return NaN if any argument is NaN
        double[] withNaN = { 1.0, Double.NaN, 2.0 };
        double maxNaN = MathUtilities.maximum(withNaN);
        assertTrue("Maximum should be NaN when any element is NaN", Double.isNaN(maxNaN));

        // Single-element array
        double[] single = { 42.0 };
        double maxSingle = MathUtilities.maximum(single);
        assertEquals("Maximum of single-element array should be the element itself", 42.0, maxSingle, 0.0);
    }
}
