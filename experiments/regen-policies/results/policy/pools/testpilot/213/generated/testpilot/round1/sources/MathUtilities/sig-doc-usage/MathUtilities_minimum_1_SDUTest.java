package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_minimum_1_SDUTest {

    @Test
    public void testMinimum() {
        // Typical mixed values
        long[] mixed = {5L, -2L, 10L, 0L};
        assertEquals(-2L, MathUtilities.minimum(mixed));

        // Single element array
        assertEquals(42L, MathUtilities.minimum(new long[]{42L}));

        // All equal values
        assertEquals(7L, MathUtilities.minimum(new long[]{7L, 7L, 7L}));

        // Extreme values (Long.MAX_VALUE and Long.MIN_VALUE)
        long[] extremes = {Long.MAX_VALUE, Long.MIN_VALUE, 0L};
        assertEquals(Long.MIN_VALUE, MathUtilities.minimum(extremes));
    }
}
