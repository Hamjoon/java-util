package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_removeItem_6_SDTest {

    @Test
    public void testRemoveItem() {
        // Normal removal from the middle
        Integer[] original = {1, 2, 3, 4, 5};
        Integer[] result = ArrayUtilities.removeItem(original, 2);
        assertArrayEquals(new Integer[]{1, 2, 4, 5}, result);
        // Original array must stay unchanged
        assertArrayEquals(new Integer[]{1, 2, 3, 4, 5}, original);

        // Removal of the first element
        Integer[] resultFirst = ArrayUtilities.removeItem(original, 0);
        assertArrayEquals(new Integer[]{2, 3, 4, 5}, resultFirst);

        // Removal of the last element
        Integer[] resultLast = ArrayUtilities.removeItem(original, original.length - 1);
        assertArrayEquals(new Integer[]{1, 2, 3, 4}, resultLast);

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
            fail("Expected ArrayIndexOutOfBoundsException for index equal to length");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // expected
        }
    }
}
