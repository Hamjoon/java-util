package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_maximum_2_SBTest {

    @Test
    public void testMaximum() {
        // Typical case with max in the middle
        long[] arr1 = {1L, 5L, 3L, 9L, 2L};
        assertEquals(9L, MathUtilities.maximum(arr1));

        // All negative values, max is the least negative
        long[] arr2 = {-10L, -3L, -7L, -1L};
        assertEquals(-1L, MathUtilities.maximum(arr2));

        // Single‑element array
        long[] arr3 = {42L};
        assertEquals(42L, MathUtilities.maximum(arr3));

        // Max at the beginning of the array
        long[] arr4 = {100L, 20L, 30L};
        assertEquals(100L, MathUtilities.maximum(arr4));

        // Max at the end of the array
        long[] arr5 = {5L, 10L, 15L};
        assertEquals(15L, MathUtilities.maximum(arr5));

        // Empty array should trigger an ArrayIndexOutOfBoundsException
        try {
            MathUtilities.maximum(new long[0]);
            fail("Expected ArrayIndexOutOfBoundsException for empty input array");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // Expected exception – test passes
        }
    }
}
