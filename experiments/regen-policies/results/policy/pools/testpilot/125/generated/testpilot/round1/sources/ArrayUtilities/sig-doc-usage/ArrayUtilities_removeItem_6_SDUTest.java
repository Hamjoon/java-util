package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_removeItem_6_SDUTest {

    @Test
    public void testRemoveItem() {
        // ----- Normal removal (middle element) -----
        Integer[] original = {1, 2, 3, 4};
        Integer[] removed = ArrayUtilities.removeItem(original, 1); // remove element at index 1 (value 2)

        // Verify result content
        assertArrayEquals(new Integer[]{1, 3, 4}, removed);
        // Verify original array unchanged
        assertArrayEquals(new Integer[]{1, 2, 3, 4}, original);
        // Verify a new array instance is returned
        assertNotSame(original, removed);

        // ----- Remove first element -----
        Integer[] firstRemoved = ArrayUtilities.removeItem(original, 0);
        assertArrayEquals(new Integer[]{2, 3, 4}, firstRemoved);

        // ----- Remove last element -----
        Integer[] lastRemoved = ArrayUtilities.removeItem(original, original.length - 1);
        assertArrayEquals(new Integer[]{1, 2, 3}, lastRemoved);

        // ----- Out‑of‑bounds: negative index -----
        try {
            ArrayUtilities.removeItem(original, -1);
            fail("Expected ArrayIndexOutOfBoundsException for negative index");
        } catch (ArrayIndexOutOfBoundsException e) {
            // expected
        }

        // ----- Out‑of‑bounds: index equal to length -----
        try {
            ArrayUtilities.removeItem(original, original.length);
            fail("Expected ArrayIndexOutOfBoundsException for index equal to length");
        } catch (ArrayIndexOutOfBoundsException e) {
            // expected
        }

        // ----- Null array handling -----
        try {
            ArrayUtilities.removeItem(null, 0);
            fail("Expected NullPointerException for null array");
        } catch (NullPointerException e) {
            // expected
        }
    }
}
