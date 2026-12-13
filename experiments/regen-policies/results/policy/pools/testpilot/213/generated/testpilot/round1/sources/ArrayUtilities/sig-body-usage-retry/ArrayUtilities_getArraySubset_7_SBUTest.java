package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_getArraySubset_7_SBUTest {

    @Test
    public void testGetArraySubset() {
        // Normal case: extract a middle subset
        String[] full = {"a", "b", "c", "d", "e"};
        String[] sub = ArrayUtilities.getArraySubset(full, 1, 4);
        assertArrayEquals(new String[]{"b", "c", "d"}, sub);

        // Edge case: start == end should return an empty array of the same component type
        String[] empty = ArrayUtilities.getArraySubset(full, 2, 2);
        assertNotNull(empty);
        assertEquals(0, empty.length);
        assertEquals(String.class, empty.getClass().getComponentType());

        // Edge case: full range (start = 0, end = length) should return a copy equal to the original
        String[] copy = ArrayUtilities.getArraySubset(full, 0, full.length);
        assertArrayEquals(full, copy);
        // Ensure it's a different instance
        assertNotSame(full, copy);

        // Invalid range: start > end should throw IllegalArgumentException
        try {
            ArrayUtilities.getArraySubset(full, 4, 2);
            fail("Expected IllegalArgumentException when start > end");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // Invalid range: start < 0 should throw IllegalArgumentException (implementation uses this)
        try {
            ArrayUtilities.getArraySubset(full, -1, 3);
            fail("Expected IllegalArgumentException when start < 0");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // Invalid range: end > length should throw IllegalArgumentException (implementation uses this)
        try {
            ArrayUtilities.getArraySubset(full, 1, 6);
            fail("Expected IllegalArgumentException when end > array length");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // Null array should throw NullPointerException
        try {
            ArrayUtilities.getArraySubset(null, 0, 1);
            fail("Expected NullPointerException when array is null");
        } catch (NullPointerException e) {
            // expected
        }
    }
}
