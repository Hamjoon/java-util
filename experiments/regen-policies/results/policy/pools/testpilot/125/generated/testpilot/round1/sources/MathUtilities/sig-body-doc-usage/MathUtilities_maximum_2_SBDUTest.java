package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_maximum_2_SBDUTest {

    @Test
    public void testMaximum() {
        // Typical increasing sequence
        assertEquals(3L, MathUtilities.maximum(1L, 2L, 3L));

        // All negative numbers – the least negative is the maximum
        assertEquals(-2L, MathUtilities.maximum(-5L, -2L, -10L));

        // Include Long.MAX_VALUE to ensure it is correctly identified as the maximum
        assertEquals(Long.MAX_VALUE, MathUtilities.maximum(Long.MAX_VALUE, 0L, -1L));

        // Single‑element array should return that element
        assertEquals(42L, MathUtilities.maximum(42L));

        // Empty array should trigger an ArrayIndexOutOfBoundsException (as per current implementation)
        try {
            MathUtilities.maximum(new long[0]);
            fail("Expected ArrayIndexOutOfBoundsException for empty array");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // Expected exception – test passes
        }
    }
}
