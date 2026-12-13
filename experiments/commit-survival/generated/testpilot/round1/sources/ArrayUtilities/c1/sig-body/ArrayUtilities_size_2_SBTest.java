package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_size_2_SBTest {

    @Test
    public void testSize() {
        // null should return 0
        assertEquals(0, ArrayUtilities.size(null));

        // primitive array
        int[] intArray = {1, 2, 3, 4, 5};
        assertEquals(intArray.length, ArrayUtilities.size(intArray));

        // object array
        String[] strArray = {"a", "b", "c"};
        assertEquals(strArray.length, ArrayUtilities.size(strArray));

        // multi‑dimensional array (length is the size of the first dimension)
        double[][] matrix = new double[7][3];
        assertEquals(7, ArrayUtilities.size(matrix));

        // non‑array argument should throw IllegalArgumentException
        try {
            ArrayUtilities.size("not an array");
            fail("Expected IllegalArgumentException for non‑array argument");
        } catch (IllegalArgumentException expected) {
            // test passes
        }
    }
}
