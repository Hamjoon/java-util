package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_maximum_2_SBTest {

    @Test
    public void testMaximum() {
        // Typical case – max in the middle
        long[] arr1 = {1L, 5L, 3L, 9L, 2L};
        assertEquals(9L, MathUtilities.maximum(arr1));

        // All negative values – max is the least negative
        long[] arr2 = {-10L, -5L, -20L, -3L};
        assertEquals(-3L, MathUtilities.maximum(arr2));

        // Single‑element array
        long[] arr3 = {42L};
        assertEquals(42L, MathUtilities.maximum(arr3));

        // Max at the beginning
        long[] arr4 = {100L, 1L, 2L, 3L};
        assertEquals(100L, MathUtilities.maximum(arr4));

        // Max at the end
        long[] arr5 = {1L, 2L, 3L, 200L};
        assertEquals(200L, MathUtilities.maximum(arr5));

        // Empty array – should throw ArrayIndexOutOfBoundsException
        try {
            MathUtilities.maximum(new long[0]);
            fail("Expected ArrayIndexOutOfBoundsException for empty array");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // Expected exception – test passes
        }
    }
}
