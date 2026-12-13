package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_maximum_4_SDTest {

    @Test
    public void testMaximum() {
        // Typical case with mixed values
        assertEquals(5.5, MathUtilities.maximum(1.0, 5.5, -3.2), 0.0);

        // Single element array should return that element
        assertEquals(42.0, MathUtilities.maximum(42.0), 0.0);

        // All negative values – the least negative is the maximum
        assertEquals(-1.0, MathUtilities.maximum(-5.0, -1.0, -10.0), 0.0);

        // Presence of infinities – positive infinity should dominate
        assertEquals(Double.POSITIVE_INFINITY,
                MathUtilities.maximum(Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY), 0.0);
    }
}
