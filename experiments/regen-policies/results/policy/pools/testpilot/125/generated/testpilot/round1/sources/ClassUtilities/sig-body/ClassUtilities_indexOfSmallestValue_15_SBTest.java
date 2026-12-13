package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_indexOfSmallestValue_15_SBTest {

    @Test
    public void testIndexOfSmallestValue() {
        // Null array should return -1
        assertEquals(-1, ClassUtilities.indexOfSmallestValue(null));

        // Empty array should return -1
        assertEquals(-1, ClassUtilities.indexOfSmallestValue(new int[] {}));

        // All negative values – no non‑negative element, should return -1
        assertEquals(-1, ClassUtilities.indexOfSmallestValue(new int[]{-5, -2, -10}));

        // Mix of negative and non‑negative values – smallest non‑negative is 0 at index 2
        int[] mix = {5, -1, 0, 3, -2};
        assertEquals(2, ClassUtilities.indexOfSmallestValue(mix));

        // Duplicate smallest non‑negative values – first occurrence should be returned
        int[] dup = {4, 2, 2, 7};
        assertEquals(1, ClassUtilities.indexOfSmallestValue(dup));

        // Single positive element – index 0
        assertEquals(0, ClassUtilities.indexOfSmallestValue(new int[]{9}));

        // Single negative element – no valid value, should return -1
        assertEquals(-1, ClassUtilities.indexOfSmallestValue(new int[]{-3}));

        // Larger array with several zeros – first zero at index 5 should be returned
        int[] large = {10, 3, 5, 3, 8, 0, 0, 2};
        assertEquals(5, ClassUtilities.indexOfSmallestValue(large));
    }
}
