package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_size_2_SDTest {

    @Test
    public void testSize() {
        // null should yield 0
        assertEquals("null array should have size 0", 0, ArrayUtilities.size(null));

        // primitive int array
        int[] intArray = {1, 2, 3, 4, 5};
        assertEquals("int array size", 5, ArrayUtilities.size(intArray));

        // object array
        String[] strArray = {"a", "b", "c"};
        assertEquals("String array size", 3, ArrayUtilities.size(strArray));

        // multi‑dimensional array (length is the size of the first dimension)
        double[][] multiArray = new double[2][7];
        assertEquals("multi‑dimensional array size (first dimension)", 2, ArrayUtilities.size(multiArray));

        // non‑array argument should throw IllegalArgumentException
        try {
            ArrayUtilities.size("not an array");
            fail("Expected IllegalArgumentException for non‑array argument");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
