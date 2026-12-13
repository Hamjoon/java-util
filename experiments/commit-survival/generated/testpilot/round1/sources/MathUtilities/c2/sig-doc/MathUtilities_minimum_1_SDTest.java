package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_minimum_1_SDTest {

    @Test
    public void testMinimum() {
        // Typical mixed values
        long[] mixed = {5L, -3L, 12L, 0L, 7L};
        assertEquals(-3L, MathUtilities.minimum(mixed));

        // Single element array
        long[] single = {42L};
        assertEquals(42L, MathUtilities.minimum(single));

        // All elements equal
        long[] equal = {8L, 8L, 8L};
        assertEquals(8L, MathUtilities.minimum(equal));

        // Array containing extreme long values
        long[] extremes = {Long.MAX_VALUE, 0L, Long.MIN_VALUE, 123L};
        assertEquals(Long.MIN_VALUE, MathUtilities.minimum(extremes));
    }
}
