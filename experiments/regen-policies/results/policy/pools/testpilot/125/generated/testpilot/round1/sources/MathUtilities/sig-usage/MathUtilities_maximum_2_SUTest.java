package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_maximum_2_SUTest {

    @Test
    public void testMaximum() {
        // Mixed values including extremes
        long[] mixed = {5L, -3L, 12L, 0L, Long.MAX_VALUE, Long.MIN_VALUE};
        assertEquals(Long.MAX_VALUE, MathUtilities.maximum(mixed));

        // Single element array
        long[] single = {42L};
        assertEquals(42L, MathUtilities.maximum(single));

        // All negative values
        long[] negatives = {-10L, -5L, -20L};
        assertEquals(-5L, MathUtilities.maximum(negatives));

        // Duplicate maximum values
        long[] duplicates = {3L, 7L, 7L, 2L};
        assertEquals(7L, MathUtilities.maximum(duplicates));
    }
}
