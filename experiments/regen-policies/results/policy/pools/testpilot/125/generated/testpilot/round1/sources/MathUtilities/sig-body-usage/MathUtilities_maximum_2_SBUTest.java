package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_maximum_2_SBUTest {

    @Test
    public void testMaximum() {
        // Typical case with mixed ordering
        assertEquals(5L, MathUtilities.maximum(1L, 2L, 3L, 5L, 4L));

        // All negative values – the "largest" is the one closest to zero
        assertEquals(-5L, MathUtilities.maximum(-10L, -5L, -20L));

        // Single‑element array – should return that element unchanged
        assertEquals(42L, MathUtilities.maximum(42L));

        // Extreme values – ensure Long.MAX_VALUE is correctly identified
        assertEquals(Long.MAX_VALUE, MathUtilities.maximum(Long.MIN_VALUE, 0L, Long.MAX_VALUE));

        // Null varargs should result in a NullPointerException (as the implementation accesses values[0])
        try {
            MathUtilities.maximum((long[]) null);
            fail("Expected NullPointerException when passing null array");
        } catch (NullPointerException expected) {
            // Expected path – test passes
        }
    }
}
