package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_size_2_SDUTest {

    @Test
    public void testSize() {
        // Null array should return 0
        assertEquals(0, ArrayUtilities.size(null));

        // Empty primitive array
        assertEquals(0, ArrayUtilities.size(new int[]{}));

        // Non‑empty primitive array
        assertEquals(3, ArrayUtilities.size(new int[]{1, 2, 3}));

        // Object array
        assertEquals(2, ArrayUtilities.size(new String[]{"a", "b"}));

        // Larger object array (all elements null)
        assertEquals(5, ArrayUtilities.size(new Object[5]));

        // Byte array
        assertEquals(6, ArrayUtilities.size(new byte[]{0, 1, 2, 3, 4, 5}));

        // Multi‑dimensional array – size is the length of the outer dimension
        int[][] multi = new int[2][3];
        assertEquals(2, ArrayUtilities.size(multi));

        // Passing a non‑array should throw IllegalArgumentException
        try {
            ArrayUtilities.size("not an array");
            fail("Expected IllegalArgumentException for non‑array input");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
