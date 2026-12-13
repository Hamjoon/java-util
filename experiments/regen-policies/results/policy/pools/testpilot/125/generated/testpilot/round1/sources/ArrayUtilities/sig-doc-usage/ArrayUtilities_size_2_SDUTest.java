package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_size_2_SDUTest {

    @Test
    public void testSize() {
        // null should yield 0
        assertEquals("null array should return size 0", 0, ArrayUtilities.size(null));

        // empty object array
        Object[] emptyObj = new Object[0];
        assertEquals("empty Object[] should return size 0", 0, ArrayUtilities.size(emptyObj));

        // primitive int array
        int[] intArray = {1, 2, 3, 4};
        assertEquals("int[] length should be 4", 4, ArrayUtilities.size(intArray));

        // object String array
        String[] strArray = {"a", "b", "c"};
        assertEquals("String[] length should be 3", 3, ArrayUtilities.size(strArray));

        // multi‑dimensional array (first dimension length)
        int[][] multiArray = new int[2][5];
        assertEquals("int[][] first dimension length should be 2", 2, ArrayUtilities.size(multiArray));

        // array of primitives (byte[])
        byte[] byteArray = new byte[7];
        assertEquals("byte[] length should be 7", 7, ArrayUtilities.size(byteArray));
    }
}
