package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_removeItem_6_SBTest {

    @Test
    public void testRemoveItem() {
        // Normal removal from the middle of the array
        String[] original = {"a", "b", "c", "d"};
        String[] middleRemoved = ArrayUtilities.removeItem(original, 2);
        assertEquals("Result length should be original length minus one", 3, middleRemoved.length);
        assertArrayEquals(new String[]{"a", "b", "d"}, middleRemoved);

        // Removal of the first element
        String[] firstRemoved = ArrayUtilities.removeItem(original, 0);
        assertArrayEquals(new String[]{"b", "c", "d"}, firstRemoved);

        // Removal of the last element
        String[] lastRemoved = ArrayUtilities.removeItem(original, original.length - 1);
        assertArrayEquals(new String[]{"a", "b", "c"}, lastRemoved);

        // Verify that an out‑of‑bounds index throws an exception
        try {
            ArrayUtilities.removeItem(original, -1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException | ArrayIndexOutOfBoundsException ignored) {
            // Expected exception
        }

        try {
            ArrayUtilities.removeItem(original, original.length);
            fail("Expected IndexOutOfBoundsException for index equal to length");
        } catch (IndexOutOfBoundsException | ArrayIndexOutOfBoundsException ignored) {
            // Expected exception
        }
    }
}
