package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_removeItem_6_SBUTest {

    @Test
    public void testRemoveItem() {
        // Remove a middle element from an Integer array
        Integer[] original = {1, 2, 3, 4};
        Integer[] result = ArrayUtilities.removeItem(original, 1); // removes element at index 1 (value 2)
        Integer[] expected = {1, 3, 4};
        assertArrayEquals("Middle element should be removed and remaining elements shifted", expected, result);
        // Original array must remain unchanged
        assertArrayEquals("Original array must stay unchanged", new Integer[]{1, 2, 3, 4}, original);

        // Remove the first element from a String array
        String[] strings = {"a", "b", "c"};
        String[] afterFirstRemoval = ArrayUtilities.removeItem(strings, 0);
        assertArrayEquals("First element should be removed", new String[]{"b", "c"}, afterFirstRemoval);

        // Remove the last element from the same String array
        String[] afterLastRemoval = ArrayUtilities.removeItem(strings, 2);
        assertArrayEquals("Last element should be removed", new String[]{"a", "b"}, afterLastRemoval);

        // Remove the only element from a single‑element array
        Double[] single = {3.14};
        Double[] empty = ArrayUtilities.removeItem(single, 0);
        assertEquals("Resulting array should be empty", 0, empty.length);
    }
}
