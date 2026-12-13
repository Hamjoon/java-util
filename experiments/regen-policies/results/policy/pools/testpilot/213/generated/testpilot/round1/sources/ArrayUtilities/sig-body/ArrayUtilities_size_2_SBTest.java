package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_size_2_SBTest {

    @Test
    public void testSize() {
        // null reference should be reported as size 0
        assertEquals(0, ArrayUtilities.size(null));

        // empty primitive array
        int[] emptyInt = new int[0];
        assertEquals(0, ArrayUtilities.size(emptyInt));

        // non‑empty primitive array
        int[] intArray = {1, 2, 3, 4};
        assertEquals(4, ArrayUtilities.size(intArray));

        // object array
        String[] strArray = {"a", "b", "c"};
        assertEquals(3, ArrayUtilities.size(strArray));

        // multi‑dimensional array – size is the length of the first dimension
        int[][] matrix = new int[5][10];
        assertEquals(5, ArrayUtilities.size(matrix));

        // array of objects containing null elements – length is still the array length
        Object[] objArray = new Object[2];
        assertEquals(2, ArrayUtilities.size(objArray));
    }
}
