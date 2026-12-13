package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class MathUtilities_maximum_4_STest {

    @Test
    public void testMaximum() {
        // Typical values
        double[] typical = {1.2, 3.4, -5.6, 2.2};
        double typicalResult = MathUtilities.maximum(typical);
        assertEquals(3.4, typicalResult, 0.0);

        // Presence of infinities
        double[] infinities = {Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, 0.0};
        double infinitiesResult = MathUtilities.maximum(infinities);
        assertEquals(Double.POSITIVE_INFINITY, infinitiesResult, 0.0);

        // Presence of NaN – the contract of MathUtilities.maximum is to propagate NaN
        double[] withNaN = {1.0, Double.NaN, 2.0};
        double nanResult = MathUtilities.maximum(withNaN);
        assertTrue("Result should be NaN when any element is NaN", Double.isNaN(nanResult));
    }
}
