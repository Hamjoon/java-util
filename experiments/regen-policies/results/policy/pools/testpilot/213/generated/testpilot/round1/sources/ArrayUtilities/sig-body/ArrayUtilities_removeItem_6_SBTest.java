package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_removeItem_6_SBTest {

    @Test
    public void testRemoveItem() {
        // Original array of Strings
        String[] original = {"a", "b", "c", "d"};

        // Remove an element from the middle (index 1, value "b")
        String[] middleRemoved = ArrayUtilities.removeItem(original, 1);
        assertEquals("Result length should be original length minus one", 3, middleRemoved.length);
        assertArrayEquals("Array after removing middle element is incorrect",
                new String[]{"a", "c", "d"}, middleRemoved);
        // Ensure the original array is unchanged
        assertArrayEquals("Original array must remain unchanged after removal",
                new String[]{"a", "b", "c", "d"}, original);

        // Remove the first element (index 0)
        String[] firstRemoved = ArrayUtilities.removeItem(original, 0);
        assertArrayEquals("Array after removing first element is incorrect",
                new String[]{"b", "c", "d"}, firstRemoved);

        // Remove the last element (index original.length - 1)
        String[] lastRemoved = ArrayUtilities.removeItem(original, original.length - 1);
        assertArrayEquals("Array after removing last element is incorrect",
                new String[]{"a", "b", "c"}, lastRemoved);

        // Test with an array of Integers to verify generic handling
        Integer[] intArray = {1, 2, 3};
        Integer[] intRemoved = ArrayUtilities.removeItem(intArray, 2); // remove element "3"
        assertArrayEquals("Integer array after removal is incorrect",
                new Integer[]{1, 2}, intRemoved);
    }
}
