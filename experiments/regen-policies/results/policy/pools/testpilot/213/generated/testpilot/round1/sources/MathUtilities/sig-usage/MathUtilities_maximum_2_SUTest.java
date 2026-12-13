package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_maximum_2_SUTest {

    @Test
    public void testMaximum() {
        // Typical case with mixed values
        long[] mixed = {1L, 5L, 3L, -2L, 5L};
        assertEquals(5L, MathUtilities.maximum(mixed));

        // Single element array
        long[] single = {42L};
        assertEquals(42L, MathUtilities.maximum(single));

        // All negative values
        long[] negatives = {-10L, -3L, -7L};
        assertEquals(-3L, MathUtilities.maximum(negatives));

        // Array containing Long.MAX_VALUE
        long[] containsMax = {0L, Long.MAX_VALUE, -1L};
        assertEquals(Long.MAX_VALUE, MathUtilities.maximum(containsMax));

        // Empty array – expect IllegalArgumentException (as per typical contract)
        try {
            MathUtilities.maximum(new long[0]);
            fail("Expected IllegalArgumentException for empty array");
        } catch (IllegalArgumentException expected) {
            // test passes
        }
    }
}
