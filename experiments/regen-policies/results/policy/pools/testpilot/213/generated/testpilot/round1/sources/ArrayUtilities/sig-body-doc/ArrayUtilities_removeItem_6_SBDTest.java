package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_removeItem_6_SBDTest {

    @Test
    public void testRemoveItem() {
        // Normal removal (middle element)
        Integer[] source = {1, 2, 3, 4, 5};
        Integer[] removedMid = ArrayUtilities.removeItem(source, 2);
        assertArrayEquals(new Integer[]{1, 2, 4, 5}, removedMid);
        // Original array must stay unchanged
        assertArrayEquals(new Integer[]{1, 2, 3, 4, 5}, source);

        // Remove first element
        Integer[] removedFirst = ArrayUtilities.removeItem(source, 0);
        assertArrayEquals(new Integer[]{2, 3, 4, 5}, removedFirst);

        // Remove last element
        Integer[] removedLast = ArrayUtilities.removeItem(source, source.length - 1);
        assertArrayEquals(new Integer[]{1, 2, 3, 4}, removedLast);

        // Negative index → ArrayIndexOutOfBoundsException
        try {
            ArrayUtilities.removeItem(source, -1);
            fail("Expected ArrayIndexOutOfBoundsException for negative index");
        } catch (ArrayIndexOutOfBoundsException e) {
            // expected
        }

        // Index equal to length → ArrayIndexOutOfBoundsException
        try {
            ArrayUtilities.removeItem(source, source.length);
            fail("Expected ArrayIndexOutOfBoundsException for index equal to length");
        } catch (ArrayIndexOutOfBoundsException e) {
            // expected
        }

        // Null array → NullPointerException
        try {
            ArrayUtilities.removeItem(null, 0);
            fail("Expected NullPointerException for null array");
        } catch (NullPointerException e) {
            // expected
        }
    }
}
