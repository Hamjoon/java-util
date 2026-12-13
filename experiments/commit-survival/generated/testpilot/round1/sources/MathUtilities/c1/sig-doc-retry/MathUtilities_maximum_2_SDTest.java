package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_maximum_2_SDTest {

    @Test
    public void testMaximum() {
        // Typical unsorted array with positive, zero and negative values
        long[] mixed = {5L, -3L, 12L, 0L, 12L};
        assertEquals("Maximum of mixed array should be 12", 12L, MathUtilities.maximum(mixed));

        // Single‑element array
        long[] single = {42L};
        assertEquals("Maximum of single‑element array should be the element itself", 42L, MathUtilities.maximum(single));

        // All negative values
        long[] allNegative = {-5L, -10L, -1L, -7L};
        assertEquals("Maximum of all‑negative array should be the least negative value", -1L, MathUtilities.maximum(allNegative));

        // Array containing Long.MIN_VALUE and Long.MAX_VALUE
        long[] extremes = {Long.MIN_VALUE, Long.MAX_VALUE, 0L};
        assertEquals("Maximum should be Long.MAX_VALUE when present", Long.MAX_VALUE, MathUtilities.maximum(extremes));

        // Empty array – MathUtilities.maximum currently throws ArrayIndexOutOfBoundsException
        try {
            MathUtilities.maximum(new long[0]);
            fail("Expected ArrayIndexOutOfBoundsException for empty array");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // test passes
        }

        // Null array – expect NullPointerException
        try {
            MathUtilities.maximum((long[]) null);
            fail("Expected NullPointerException for null array");
        } catch (NullPointerException expected) {
            // test passes
        }
    }
}
