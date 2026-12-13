package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_removeItem_6_SUTest {

    @Test
    public void testRemoveItem() {
        // Normal removal (middle element)
        Integer[] original = new Integer[]{1, 2, 3, 4};
        Integer[] removedMiddle = ArrayUtilities.removeItem(original, 1);
        assertArrayEquals(new Integer[]{1, 3, 4}, removedMiddle);
        // Ensure the original array is unchanged
        assertArrayEquals(new Integer[]{1, 2, 3, 4}, original);

        // Removal of the last element
        Integer[] removedLast = ArrayUtilities.removeItem(original, 3);
        assertArrayEquals(new Integer[]{1, 2, 3}, removedLast);

        // Removal with a negative index should throw IndexOutOfBoundsException
        try {
            ArrayUtilities.removeItem(original, -1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        // Removal with an index equal to the array length should throw IndexOutOfBoundsException
        try {
            ArrayUtilities.removeItem(original, original.length);
            fail("Expected IndexOutOfBoundsException for index equal to length");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }
}
