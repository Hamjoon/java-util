package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_size_2_SBDTest {

    @Test
    public void testSize() {
        // Null input should return 0
        assertEquals("Null array should have size 0", 0, ArrayUtilities.size(null));

        // Primitive array
        int[] intArray = {1, 2, 3, 4};
        assertEquals("int[] length should be reported correctly", 4, ArrayUtilities.size(intArray));

        // Object array
        String[] strArray = {"a", "b", "c"};
        assertEquals("String[] length should be reported correctly", 3, ArrayUtilities.size(strArray));

        // Multi‑dimensional array (size is the length of the first dimension)
        int[][] multiArray = new int[2][5];
        assertEquals("int[][] first dimension length should be reported", 2, ArrayUtilities.size(multiArray));

        // Non‑array argument should throw IllegalArgumentException
        try {
            ArrayUtilities.size(Integer.valueOf(42));
            fail("Expected IllegalArgumentException when passing a non‑array object");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
