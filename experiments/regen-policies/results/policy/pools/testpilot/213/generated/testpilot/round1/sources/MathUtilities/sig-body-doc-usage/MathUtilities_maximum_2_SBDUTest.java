package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_maximum_2_SBDUTest {

    @Test
    public void testMaximum() {
        // Typical case
        assertEquals(5L, MathUtilities.maximum(1L, 2L, 3L, 5L, 4L));

        // All negative values
        assertEquals(-5L, MathUtilities.maximum(-10L, -5L, -20L));

        // Single element array
        assertEquals(42L, MathUtilities.maximum(42L));

        // Mix of extreme values
        assertEquals(Long.MAX_VALUE, MathUtilities.maximum(Long.MAX_VALUE, Long.MIN_VALUE, 0L));

        // Empty array should trigger an ArrayIndexOutOfBoundsException
        try {
            MathUtilities.maximum(new long[0]);
            fail("Expected ArrayIndexOutOfBoundsException for empty array");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // Expected exception – test passes
        }
    }
}
