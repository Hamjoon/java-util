package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_maximum_2_SDTest {

    @Test
    public void testMaximum() {
        // Typical mixed values
        long[] mixed = {1L, 5L, 3L, 9L, -2L};
        assertEquals("Maximum of mixed array should be 9", 9L, MathUtilities.maximum(mixed));

        // Single element array
        long[] single = {42L};
        assertEquals("Maximum of single‑element array should be the element itself", 42L, MathUtilities.maximum(single));

        // All negative values
        long[] allNegative = {-10L, -5L, -1L, -7L};
        assertEquals("Maximum of all‑negative array should be the least negative value", -1L, MathUtilities.maximum(allNegative));

        // Array containing Long.MAX_VALUE
        long[] withMax = {0L, Long.MAX_VALUE, -100L};
        assertEquals("Maximum should be Long.MAX_VALUE when present", Long.MAX_VALUE, MathUtilities.maximum(withMax));

        // Null array should result in NullPointerException (as per typical contract)
        try {
            MathUtilities.maximum((long[]) null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // Expected exception
        }
    }
}
