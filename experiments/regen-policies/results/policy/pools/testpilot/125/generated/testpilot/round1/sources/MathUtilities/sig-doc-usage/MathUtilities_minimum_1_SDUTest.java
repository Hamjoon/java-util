package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_minimum_1_SDUTest {

    @Test
    public void testMinimum() {
        // Typical case with mixed positive and negative values, including duplicates
        long[] mixed = {5L, -2L, 3L, -2L, 10L};
        assertEquals("Minimum of mixed values should be -2", -2L, MathUtilities.minimum(mixed));

        // Single‑element array – the element itself is the minimum
        long[] single = {42L};
        assertEquals("Minimum of single‑element array should be the element itself", 42L, MathUtilities.minimum(single));

        // Edge values: Long.MAX_VALUE, Long.MIN_VALUE and zero
        long[] extremes = {Long.MAX_VALUE, Long.MIN_VALUE, 0L};
        assertEquals("Minimum of extremes should be Long.MIN_VALUE", Long.MIN_VALUE, MathUtilities.minimum(extremes));

        // Null array – the method is expected to reject null input.
        // The exact exception type is not documented, so we accept either IllegalArgumentException or NullPointerException.
        try {
            MathUtilities.minimum((long[]) null);
            fail("Calling minimum with a null array should throw an exception");
        } catch (IllegalArgumentException | NullPointerException expected) {
            // Expected path – test passes
        }
    }
}
