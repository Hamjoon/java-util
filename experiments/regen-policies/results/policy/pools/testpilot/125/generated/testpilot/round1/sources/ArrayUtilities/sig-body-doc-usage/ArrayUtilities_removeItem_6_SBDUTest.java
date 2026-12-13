package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_removeItem_6_SBDUTest {

    @Test
    public void testRemoveItem() {
        // Normal removal (middle element)
        Integer[] original = new Integer[]{1, 2, 3, 4};
        Integer[] removedMiddle = ArrayUtilities.removeItem(original, 1);
        assertArrayEquals(new Integer[]{1, 3, 4}, removedMiddle);
        // Original array must stay unchanged
        assertArrayEquals(new Integer[]{1, 2, 3, 4}, original);

        // Remove first element
        Integer[] removedFirst = ArrayUtilities.removeItem(original, 0);
        assertArrayEquals(new Integer[]{2, 3, 4}, removedFirst);

        // Remove last element
        Integer[] removedLast = ArrayUtilities.removeItem(original, original.length - 1);
        assertArrayEquals(new Integer[]{1, 2, 3}, removedLast);

        // Null array should throw NullPointerException
        try {
            ArrayUtilities.removeItem(null, 0);
            fail("Expected NullPointerException for null array");
        } catch (NullPointerException expected) {
            // expected
        }

        // Negative index should throw ArrayIndexOutOfBoundsException
        try {
            ArrayUtilities.removeItem(original, -1);
            fail("Expected ArrayIndexOutOfBoundsException for negative index");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // expected
        }

        // Index equal to length should throw ArrayIndexOutOfBoundsException
        try {
            ArrayUtilities.removeItem(original, original.length);
            fail("Expected ArrayIndexOutOfBoundsException for index >= length");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // expected
        }
    }
}
