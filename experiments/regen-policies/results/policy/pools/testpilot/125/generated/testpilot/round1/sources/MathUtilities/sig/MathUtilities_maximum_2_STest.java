package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_maximum_2_STest {

    @Test
    public void testMaximum() {
        // Typical case with mixed values
        long[] mixed = {1L, 5L, 3L, 9L, 2L};
        assertEquals(9L, MathUtilities.maximum(mixed));

        // All negative values
        long[] negatives = {-10L, -3L, -7L, -1L};
        assertEquals(-1L, MathUtilities.maximum(negatives));

        // Single element array
        long[] single = {42L};
        assertEquals(42L, MathUtilities.maximum(single));

        // Duplicate maximum values
        long[] duplicates = {5L, 5L, 5L};
        assertEquals(5L, MathUtilities.maximum(duplicates));

        // Extreme values (Long.MIN_VALUE and Long.MAX_VALUE)
        long[] extremes = {Long.MIN_VALUE, 0L, Long.MAX_VALUE};
        assertEquals(Long.MAX_VALUE, MathUtilities.maximum(extremes));
    }
}
