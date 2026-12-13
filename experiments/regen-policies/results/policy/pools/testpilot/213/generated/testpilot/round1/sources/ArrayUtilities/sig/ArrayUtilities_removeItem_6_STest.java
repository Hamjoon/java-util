package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_removeItem_6_STest {

    @Test
    public void testRemoveItem() {
        // Normal removal from the middle
        String[] original = {"a", "b", "c", "d"};
        String[] removedMiddle = ArrayUtilities.removeItem(original, 2);
        assertArrayEquals(new String[]{"a", "b", "d"}, removedMiddle);
        // Ensure the original array is unchanged
        assertArrayEquals(new String[]{"a", "b", "c", "d"}, original);

        // Removal of the first element
        String[] removedFirst = ArrayUtilities.removeItem(original, 0);
        assertArrayEquals(new String[]{"b", "c", "d"}, removedFirst);

        // Removal of the last element
        String[] removedLast = ArrayUtilities.removeItem(original, original.length - 1);
        assertArrayEquals(new String[]{"a", "b", "c"}, removedLast);

        // Invalid index: negative
        try {
            ArrayUtilities.removeItem(original, -1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        // Invalid index: equal to length
        try {
            ArrayUtilities.removeItem(original, original.length);
            fail("Expected IndexOutOfBoundsException for index equal to array length");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }
}
