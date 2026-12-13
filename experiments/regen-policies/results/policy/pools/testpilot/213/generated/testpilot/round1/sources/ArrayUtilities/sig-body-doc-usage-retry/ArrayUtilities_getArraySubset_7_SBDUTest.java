package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_getArraySubset_7_SBDUTest {

    @Test
    public void testGetArraySubset() {
        // Normal case – verify correct subset and that the original array is untouched
        String[] full = {"a", "b", "c", "d", "e"};
        String[] sub = ArrayUtilities.getArraySubset(full, 1, 4);
        assertArrayEquals(new String[]{"b", "c", "d"}, sub);
        // original array must remain unchanged
        assertArrayEquals(new String[]{"a", "b", "c", "d", "e"}, full);

        // Edge case – empty range (start == end) should return an empty array of the same component type
        Integer[] numbers = {1, 2, 3, 4};
        Integer[] empty = ArrayUtilities.getArraySubset(numbers, 2, 2);
        assertNotNull(empty);
        assertEquals(0, empty.length);

        // Exception case – start index negative
        try {
            ArrayUtilities.getArraySubset(full, -1, 3);
            fail("Expected ArrayIndexOutOfBoundsException for negative start index");
        } catch (ArrayIndexOutOfBoundsException e) {
            // expected
        }

        // End index beyond array length – the method clamps the end to the array length
        // (i.e., it returns the elements from start up to the last element)
        String[] subClamped = ArrayUtilities.getArraySubset(full, 1, 6);
        assertArrayEquals(new String[]{"b", "c", "d", "e"}, subClamped);

        // Exception case – start greater than end
        try {
            ArrayUtilities.getArraySubset(full, 4, 2);
            fail("Expected ArrayIndexOutOfBoundsException for start > end");
        } catch (ArrayIndexOutOfBoundsException e) {
            // expected
        }

        // Exception case – null array
        try {
            ArrayUtilities.getArraySubset(null, 0, 1);
            fail("Expected NullPointerException for null input array");
        } catch (NullPointerException e) {
            // expected
        }
    }
}
