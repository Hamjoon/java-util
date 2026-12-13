package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_removeItem_6_STest {

    @Test
    public void testRemoveItem() {
        // Normal removal in the middle
        String[] original = {"a", "b", "c", "d"};
        String[] result = ArrayUtilities.removeItem(original, 2);
        assertArrayEquals(new String[]{"a", "b", "d"}, result);
        // Original array must stay unchanged
        assertArrayEquals(new String[]{"a", "b", "c", "d"}, original);

        // Remove first element
        String[] resultFirst = ArrayUtilities.removeItem(original, 0);
        assertArrayEquals(new String[]{"b", "c", "d"}, resultFirst);

        // Remove last element
        String[] resultLast = ArrayUtilities.removeItem(original, original.length - 1);
        assertArrayEquals(new String[]{"a", "b", "c"}, resultLast);

        // Out‑of‑bounds indices should throw IndexOutOfBoundsException
        try {
            ArrayUtilities.removeItem(original, -1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException ignored) {
        }

        try {
            ArrayUtilities.removeItem(original, original.length);
            fail("Expected IndexOutOfBoundsException for index equal to length");
        } catch (IndexOutOfBoundsException ignored) {
        }
    }
}
