package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_minimum_1_SBDUTest {

    @Test
    public void testMinimum() {
        // Mixed positive, negative and zero values
        long[] mixed = {5L, 2L, 9L, -3L, 0L};
        assertEquals(-3L, MathUtilities.minimum(mixed));

        // Include extreme long values
        long[] extremes = {Long.MAX_VALUE, Long.MIN_VALUE, 0L, 123L};
        assertEquals(Long.MIN_VALUE, MathUtilities.minimum(extremes));

        // Single‑element array should return that element
        long[] single = {42L};
        assertEquals(42L, MathUtilities.minimum(single));

        // All elements equal
        long[] allEqual = {7L, 7L, 7L, 7L};
        assertEquals(7L, MathUtilities.minimum(allEqual));
    }
}
