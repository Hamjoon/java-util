package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_size_2_SBUTest {

    @Test
    public void testSize() {
        // null input should return 0
        assertEquals(0, ArrayUtilities.size(null));

        // primitive int array
        int[] intArray = {1, 2, 3, 4};
        assertEquals(intArray.length, ArrayUtilities.size(intArray));

        // object array
        String[] strArray = {"a", "b", "c"};
        assertEquals(strArray.length, ArrayUtilities.size(strArray));

        // multi‑dimensional array – size is the length of the outer dimension
        double[][] matrix = new double[5][10];
        assertEquals(5, ArrayUtilities.size(matrix));

        // empty array
        Object[] emptyArray = new Object[0];
        assertEquals(0, ArrayUtilities.size(emptyArray));

        // non‑array argument should throw IllegalArgumentException
        try {
            ArrayUtilities.size("not an array");
            fail("Expected IllegalArgumentException for non‑array argument");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
