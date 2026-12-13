package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_size_2_SBDTest {

    @Test
    public void testSize() {
        // null should yield 0
        assertEquals(0, ArrayUtilities.size(null));

        // primitive array
        int[] intArray = new int[5];
        assertEquals(5, ArrayUtilities.size(intArray));

        // object array
        String[] strArray = new String[] {"a", "b", "c"};
        assertEquals(3, ArrayUtilities.size(strArray));

        // multi‑dimensional array – size is the length of the first dimension
        int[][] multiArray = new int[2][4];
        assertEquals(2, ArrayUtilities.size(multiArray));

        // non‑array argument should throw IllegalArgumentException
        try {
            ArrayUtilities.size("not an array");
            fail("Expected IllegalArgumentException for non‑array argument");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
