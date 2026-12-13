package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_removeItem_6_SDTest {

    @Test
    public void testRemoveItem() {
        // Normal removal (middle element)
        Integer[] original = {1, 2, 3, 4, 5};
        Integer[] removedMiddle = ArrayUtilities.removeItem(original, 2);
        assertArrayEquals(new Integer[]{1, 2, 4, 5}, removedMiddle);
        // Original array must stay unchanged
        assertArrayEquals(new Integer[]{1, 2, 3, 4, 5}, original);

        // Remove first element
        Integer[] removedFirst = ArrayUtilities.removeItem(original, 0);
        assertArrayEquals(new Integer[]{2, 3, 4, 5}, removedFirst);

        // Remove last element
        Integer[] removedLast = ArrayUtilities.removeItem(original, original.length - 1);
        assertArrayEquals(new Integer[]{1, 2, 3, 4}, removedLast);

        // Out‑of‑bounds: negative index
        try {
            ArrayUtilities.removeItem(original, -1);
            fail("Expected ArrayIndexOutOfBoundsException for negative index");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // expected
        }

        // Out‑of‑bounds: index equal to length
        try {
            ArrayUtilities.removeItem(original, original.length);
            fail("Expected ArrayIndexOutOfBoundsException for index equal to length");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // expected
        }

        // Null array should throw NullPointerException
        try {
            ArrayUtilities.removeItem(null, 0);
            fail("Expected NullPointerException for null array");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
