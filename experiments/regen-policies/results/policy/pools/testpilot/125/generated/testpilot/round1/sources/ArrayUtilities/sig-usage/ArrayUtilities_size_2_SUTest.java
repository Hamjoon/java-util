package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_size_2_SUTest {

    @Test
    public void testSize() {
        // null should be reported as size 0
        assertEquals(0, ArrayUtilities.size(null));

        // empty object array
        Object[] emptyObj = new Object[0];
        assertEquals(0, ArrayUtilities.size(emptyObj));

        // non‑empty object array
        String[] strings = {"a", "b", "c"};
        assertEquals(3, ArrayUtilities.size(strings));

        // primitive int array
        int[] ints = {1, 2, 3, 4};
        assertEquals(4, ArrayUtilities.size(ints));

        // primitive byte array
        byte[] bytes = new byte[5];
        assertEquals(5, ArrayUtilities.size(bytes));

        // multi‑dimensional array – size is the length of the first dimension
        int[][] matrix = new int[2][3];
        assertEquals(2, ArrayUtilities.size(matrix));
    }
}
