package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class MathUtilities_maximum_2_SBDTest {

    @Test
    public void testMaximum() {
        // Typical case with mixed positive numbers
        long[] mixed = {1L, 5L, 3L, 9L, 2L};
        assertEquals("Maximum of mixed array should be 9", 9L, MathUtilities.maximum(mixed));

        // All negative numbers
        long[] negatives = {-10L, -5L, -20L};
        assertEquals("Maximum of all‑negative array should be -5", -5L, MathUtilities.maximum(negatives));

        // Single element array
        long[] single = {42L};
        assertEquals("Maximum of single‑element array should be the element itself", 42L, MathUtilities.maximum(single));

        // Edge values: Long.MIN_VALUE and Long.MAX_VALUE
        long[] extremes = {Long.MIN_VALUE, 0L, Long.MAX_VALUE};
        assertEquals("Maximum should be Long.MAX_VALUE", Long.MAX_VALUE, MathUtilities.maximum(extremes));

        // Empty array – should throw ArrayIndexOutOfBoundsException (as implementation accesses values[0])
        try {
            MathUtilities.maximum(new long[0]);
            fail("Expected ArrayIndexOutOfBoundsException for empty array");
        } catch (ArrayIndexOutOfBoundsException e) {
            // Expected exception – test passes
        }
    }
}
