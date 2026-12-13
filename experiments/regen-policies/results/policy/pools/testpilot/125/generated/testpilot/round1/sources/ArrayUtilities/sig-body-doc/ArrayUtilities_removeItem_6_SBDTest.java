package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.junit.Assert.assertThrows;

public class ArrayUtilities_removeItem_6_SBDTest {

    @Test
    public void testRemoveItem() {
        // Normal removal – middle element
        Integer[] original = {1, 2, 3, 4, 5};
        Integer[] middleRemoved = ArrayUtilities.removeItem(original, 2);
        assertArrayEquals(new Integer[]{1, 2, 4, 5}, middleRemoved);
        // original must stay unchanged
        assertArrayEquals(new Integer[]{1, 2, 3, 4, 5}, original);

        // Removal – first element
        Integer[] firstRemoved = ArrayUtilities.removeItem(original, 0);
        assertArrayEquals(new Integer[]{2, 3, 4, 5}, firstRemoved);

        // Removal – last element
        Integer[] lastRemoved = ArrayUtilities.removeItem(original, original.length - 1);
        assertArrayEquals(new Integer[]{1, 2, 3, 4}, lastRemoved);

        // Null array should throw NPE
        assertThrows(NullPointerException.class, () -> ArrayUtilities.removeItem(null, 0));

        // Negative index should throw AIOOBE
        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> ArrayUtilities.removeItem(original, -1));

        // Index equal to length should throw AIOOBE
        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> ArrayUtilities.removeItem(original, original.length));
    }
}
