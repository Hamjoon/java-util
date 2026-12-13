package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_maximum_2_SDTest {

    @Test
    public void testMaximum() {
        // Typical mixed values
        long[] mixed = {5L, -3L, 12L, 7L, 12L};
        assertEquals(12L, MathUtilities.maximum(mixed));

        // Single element array
        long[] single = {42L};
        assertEquals(42L, MathUtilities.maximum(single));

        // All negative values
        long[] negatives = {-10L, -20L, -3L, -50L};
        assertEquals(-3L, MathUtilities.maximum(negatives));

        // Contains Long.MAX_VALUE
        long[] containsMax = {0L, Long.MAX_VALUE, -1L};
        assertEquals(Long.MAX_VALUE, MathUtilities.maximum(containsMax));

        // Empty array should throw an exception (the current implementation throws
        // ArrayIndexOutOfBoundsException). Adjust the test to expect that.
        try {
            MathUtilities.maximum(new long[0]);
            fail("Expected an exception for empty array");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // expected exception – test passes
        }
    }
}
