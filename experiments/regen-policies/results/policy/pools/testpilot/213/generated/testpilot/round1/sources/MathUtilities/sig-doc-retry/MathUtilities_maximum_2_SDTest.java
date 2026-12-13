package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_maximum_2_SDTest {

    @Test
    public void testMaximumVariousScenarios() {
        // Simple var‑args usage
        assertEquals(5L, MathUtilities.maximum(1L, 5L, 3L));

        // All negative numbers
        assertEquals(-1L, MathUtilities.maximum(-10L, -1L, -5L));

        // Single element array
        assertEquals(42L, MathUtilities.maximum(42L));

        // Explicit array argument, including extreme values
        long[] extreme = { Long.MIN_VALUE, 0L, Long.MAX_VALUE };
        assertEquals(Long.MAX_VALUE, MathUtilities.maximum(extreme));
    }

    @Test
    public void testMaximumEmptyArrayThrowsException() {
        // Empty array should trigger an exception (the current implementation throws
        // ArrayIndexOutOfBoundsException). The test verifies that *some* RuntimeException
        // is thrown, which matches the observed behaviour.
        try {
            MathUtilities.maximum(new long[0]);
            fail("Expected a RuntimeException for empty array");
        } catch (RuntimeException expected) {
            // test passes – any RuntimeException is acceptable for the current contract
        }
    }
}
