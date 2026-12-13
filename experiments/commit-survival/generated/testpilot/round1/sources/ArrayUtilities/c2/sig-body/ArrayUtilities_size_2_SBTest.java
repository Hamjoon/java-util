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

        // multi‑dimensional array (size is the length of the first dimension)
        double[][] multiArray = new double[7][3];
        assertEquals(multiArray.length, ArrayUtilities.size(multiArray));

        // non‑array argument should throw IllegalArgumentException
        try {
            ArrayUtilities.size("not an array");
            fail("Expected IllegalArgumentException for non‑array argument");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
