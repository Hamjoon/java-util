package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_indexOfSmallestValue_15_SDTest {

    @Test
    public void testIndexOfSmallestValue() {
        // Typical case with distinct values
        int[] distinct = {5, 2, 9, 1, 3};
        assertEquals("Index of smallest value should be 3 (value 1)", 3, ClassUtilities.indexOfSmallestValue(distinct));

        // Case with duplicate smallest values – should return the first occurrence
        int[] duplicates = {4, 1, 2, 1, 3};
        assertEquals("Index of first smallest value should be 1", 1, ClassUtilities.indexOfSmallestValue(duplicates));

        // Empty array – should return -1
        int[] empty = {};
        assertEquals("Empty array should return -1", -1, ClassUtilities.indexOfSmallestValue(empty));

        // Single‑element array – the only index is the smallest
        int[] single = {42};
        assertEquals("Single element array should return index 0", 0, ClassUtilities.indexOfSmallestValue(single));
    }
}
