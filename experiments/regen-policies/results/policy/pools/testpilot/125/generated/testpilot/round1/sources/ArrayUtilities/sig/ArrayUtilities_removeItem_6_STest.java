package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

public class ArrayUtilities_removeItem_6_STest {

    @Test
    public void testRemoveItem() {
        // Original array
        Integer[] original = new Integer[]{1, 2, 3, 4};

        // Remove middle element (index 2)
        Integer[] removedMiddle = ArrayUtilities.removeItem(original, 2);
        assertArrayEquals(new Integer[]{1, 2, 4}, removedMiddle);
        // original must stay unchanged
        assertArrayEquals(new Integer[]{1, 2, 3, 4}, original);

        // Remove first element (index 0)
        Integer[] removedFirst = ArrayUtilities.removeItem(original, 0);
        assertArrayEquals(new Integer[]{2, 3, 4}, removedFirst);

        // Remove last element (index 3)
        Integer[] removedLast = ArrayUtilities.removeItem(original, 3);
        assertArrayEquals(new Integer[]{1, 2, 3}, removedLast);

        // Verify that a new array instance is returned (not the same reference)
        assertNotSame(original, removedMiddle);
        assertNotSame(original, removedFirst);
        assertNotSame(original, removedLast);

        // Test out‑of‑bounds indices – should throw an exception
        try {
            ArrayUtilities.removeItem(original, -1);
            fail("Expected ArrayIndexOutOfBoundsException for negative index");
        } catch (ArrayIndexOutOfBoundsException | IndexOutOfBoundsException ignored) {
            // expected
        }

        try {
            ArrayUtilities.removeItem(original, original.length);
            fail("Expected ArrayIndexOutOfBoundsException for index equal to length");
        } catch (ArrayIndexOutOfBoundsException | IndexOutOfBoundsException ignored) {
            // expected
        }
    }
}
