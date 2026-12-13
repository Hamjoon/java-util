package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_maximum_2_SDTest {

    @Test
    public void testMaximum() {
        // Simple var‑args usage
        assertEquals(5L, MathUtilities.maximum(1L, 5L, 3L));

        // All negative numbers
        assertEquals(-1L, MathUtilities.maximum(-10L, -1L, -5L));

        // Single element array
        assertEquals(42L, MathUtilities.maximum(42L));

        // Explicit array argument, including extreme values
        long[] extreme = { Long.MIN_VALUE, 0L, Long.MAX_VALUE };
        assertEquals(Long.MAX_VALUE, MathUtilities.maximum(extreme));

        // Empty array should trigger an IllegalArgumentException (as per typical contract)
        try {
            MathUtilities.maximum(new long[0]);
            fail("Expected IllegalArgumentException for empty array");
        } catch (IllegalArgumentException expected) {
            // test passes
        }
    }
}
