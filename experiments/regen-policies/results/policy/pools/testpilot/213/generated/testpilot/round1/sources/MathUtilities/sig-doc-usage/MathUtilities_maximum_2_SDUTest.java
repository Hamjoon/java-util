package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_maximum_2_SDUTest {

    @Test
    public void testMaximum() {
        // Typical case with several values
        assertEquals(5L, MathUtilities.maximum(1L, 2L, 5L, 3L));

        // All negative values – the “largest” (closest to zero) should be returned
        assertEquals(-1L, MathUtilities.maximum(-5L, -1L, -3L, -10L));

        // Single‑element array – the element itself is the maximum
        assertEquals(42L, MathUtilities.maximum(42L));

        // Mixed extreme values – ensure Long.MAX_VALUE is correctly identified
        assertEquals(Long.MAX_VALUE, MathUtilities.maximum(Long.MIN_VALUE, Long.MAX_VALUE, 0L));
    }
}
