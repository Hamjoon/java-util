package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_removeItem_6_SBTest {

    @Test
    public void testRemoveItem() {
        // Basic removal in the middle
        Integer[] original = {1, 2, 3, 4};
        Integer[] removedMid = ArrayUtilities.removeItem(original, 2);
        assertArrayEquals(new Integer[]{1, 2, 4}, removedMid);
        // original array must stay unchanged
        assertEquals(4, original.length);
        assertArrayEquals(new Integer[]{1, 2, 3, 4}, original);

        // Removal at the beginning
        Integer[] removedFirst = ArrayUtilities.removeItem(original, 0);
        assertArrayEquals(new Integer[]{2, 3, 4}, removedFirst);

        // Removal at the end
        Integer[] removedLast = ArrayUtilities.removeItem(original, original.length - 1);
        assertArrayEquals(new Integer[]{1, 2, 3}, removedLast);

        // Removal with a different component type (String)
        String[] strings = {"a", "b", "c"};
        String[] removedString = ArrayUtilities.removeItem(strings, 1);
        assertArrayEquals(new String[]{"a", "c"}, removedString);

        // Verify that an illegal index throws the expected exception
        try {
            ArrayUtilities.removeItem(original, -1);
            fail("Expected ArrayIndexOutOfBoundsException for negative index");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // expected
        }

        try {
            ArrayUtilities.removeItem(original, original.length);
            fail("Expected ArrayIndexOutOfBoundsException for index equal to length");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // expected
        }
    }
}
