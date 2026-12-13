package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_maximum_2_SBDTest {

    @Test
    public void testMaximum() {
        // Typical mixed values
        long[] mixed = new long[] { -10L, 0L, 5L, 100L, 50L };
        assertEquals("Maximum of mixed array should be 100", 100L, MathUtilities.maximum(mixed));

        // Single element array
        long[] single = new long[] { 42L };
        assertEquals("Maximum of single‑element array should be the element itself", 42L, MathUtilities.maximum(single));

        // All equal values
        long[] equal = new long[] { 7L, 7L, 7L };
        assertEquals("Maximum of all‑equal array should be that value", 7L, MathUtilities.maximum(equal));

        // Array containing Long.MAX_VALUE
        long[] withMax = new long[] { -1L, Long.MAX_VALUE, 0L, 123456789L };
        assertEquals("Maximum should be Long.MAX_VALUE when present", Long.MAX_VALUE, MathUtilities.maximum(withMax));

        // Empty array should throw ArrayIndexOutOfBoundsException
        try {
            MathUtilities.maximum(new long[0]);
            fail("Expected ArrayIndexOutOfBoundsException for empty array");
        } catch (ArrayIndexOutOfBoundsException e) {
            // expected
        }
    }
}
