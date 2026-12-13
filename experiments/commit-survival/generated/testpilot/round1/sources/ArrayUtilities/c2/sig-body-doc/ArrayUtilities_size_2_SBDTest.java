package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_size_2_SBDTest {

    @Test
    public void testSize() {
        // null should return 0
        assertEquals(0, ArrayUtilities.size(null));

        // primitive array
        int[] intArray = {1, 2, 3};
        assertEquals(3, ArrayUtilities.size(intArray));

        // object array
        String[] strArray = {"a", "b"};
        assertEquals(2, ArrayUtilities.size(strArray));

        // multi‑dimensional array (size is length of first dimension)
        int[][] multiArray = {{1, 2}, {3, 4, 5}, {6}};
        assertEquals(3, ArrayUtilities.size(multiArray));

        // non‑array argument should throw IllegalArgumentException
        try {
            ArrayUtilities.size(new Object());
            fail("Expected IllegalArgumentException for non‑array argument");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
