package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_removeItem_6_SUTest {

    @Test
    public void testRemoveItem() {
        // original array
        Integer[] original = new Integer[]{1, 2, 3, 4};

        // remove middle element (index 1, value 2)
        Integer[] removedMiddle = ArrayUtilities.removeItem(original, 1);
        assertArrayEquals(new Integer[]{1, 3, 4}, removedMiddle);
        // original must stay unchanged
        assertArrayEquals(new Integer[]{1, 2, 3, 4}, original);

        // remove first element (index 0)
        Integer[] removedFirst = ArrayUtilities.removeItem(original, 0);
        assertArrayEquals(new Integer[]{2, 3, 4}, removedFirst);

        // remove last element (index length-1)
        Integer[] removedLast = ArrayUtilities.removeItem(original, original.length - 1);
        assertArrayEquals(new Integer[]{1, 2, 3}, removedLast);

        // out‑of‑bounds: negative index
        try {
            ArrayUtilities.removeItem(original, -1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }

        // out‑of‑bounds: index equal to length
        try {
            ArrayUtilities.removeItem(original, original.length);
            fail("Expected IndexOutOfBoundsException for index equal to length");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }
    }
}
