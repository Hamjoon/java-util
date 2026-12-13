package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_indexOfSmallestValue_15_SBDTest {

    @Test
    public void testIndexOfSmallestValue() {
        // Null array should return -1
        assertEquals("null array", -1, ClassUtilities.indexOfSmallestValue(null));

        // Empty array should return -1
        assertEquals("empty array", -1, ClassUtilities.indexOfSmallestValue(new int[0]));

        // Single element (non‑negative) – index 0
        assertEquals("single positive", 0, ClassUtilities.indexOfSmallestValue(new int[]{42}));

        // Single negative element – should be ignored, result -1
        assertEquals("single negative", -1, ClassUtilities.indexOfSmallestValue(new int[]{-5}));

        // Multiple values, smallest is unique
        int[] mixed1 = {10, 3, 7, 2, 9};
        assertEquals("unique smallest", 3, ClassUtilities.indexOfSmallestValue(mixed1));

        // Multiple values, smallest appears twice – first occurrence should be returned
        int[] mixed2 = {4, 1, 5, 1, 8};
        assertEquals("duplicate smallest", 1, ClassUtilities.indexOfSmallestValue(mixed2));

        // Array containing zeros – zero is the smallest non‑negative value
        int[] withZero = {5, 0, 3, 0, 2};
        assertEquals("zero as smallest", 1, ClassUtilities.indexOfSmallestValue(withZero));

        // All negative values – none satisfy > -1, expect -1
        int[] allNegatives = {-10, -3, -7, -1};
        assertEquals("all negatives", -1, ClassUtilities.indexOfSmallestValue(allNegatives));

        // Mixed negative and non‑negative – should ignore negatives
        int[] mixedNegPos = {-2, 4, -1, 3, 0};
        // smallest non‑negative is 0 at index 4
        assertEquals("mixed negatives and positives", 4, ClassUtilities.indexOfSmallestValue(mixedNegPos));
    }
}
