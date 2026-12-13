package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_indexOfSmallestValue_15_STest {

    @Test
    public void testIndexOfSmallestValue() {
        // Typical case – distinct values
        int[] typical = {7, 3, 9, 4, 2, 8};
        assertEquals("Index of smallest value should be 4 (value 2)", 4,
                ClassUtilities.indexOfSmallestValue(typical));

        // Duplicate smallest values – should return the first occurrence
        int[] duplicate = {5, 1, 3, 1, 4};
        assertEquals("Index of first smallest value should be 1", 1,
                ClassUtilities.indexOfSmallestValue(duplicate));

        // Negative numbers – smallest is the most negative
        int[] negatives = {0, -2, -5, -3, -5};
        assertEquals("Index of smallest (most negative) value should be 2", 2,
                ClassUtilities.indexOfSmallestValue(negatives));

        // Empty array – expected sentinel value (commonly -1)
        int[] empty = new int[0];
        assertEquals("Empty array should return -1", -1,
                ClassUtilities.indexOfSmallestValue(empty));

        // Null array – also expected to return -1
        assertEquals("Null array should return -1", -1,
                ClassUtilities.indexOfSmallestValue(null));
    }
}
