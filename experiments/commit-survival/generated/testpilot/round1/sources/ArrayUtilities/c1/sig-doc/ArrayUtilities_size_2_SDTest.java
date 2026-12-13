package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_size_2_SDTest {

    @Test
    public void testSize() {
        // null should be reported as size 0
        assertEquals(0, ArrayUtilities.size(null));

        // primitive array
        int[] intArray = new int[5];
        assertEquals(5, ArrayUtilities.size(intArray));

        // object array
        String[] strArray = new String[] {"a", "b"};
        assertEquals(2, ArrayUtilities.size(strArray));

        // empty array
        double[] emptyArray = new double[0];
        assertEquals(0, ArrayUtilities.size(emptyArray));

        // multi‑dimensional array – size is the length of the outermost dimension
        int[][] multiArray = new int[3][4];
        assertEquals(3, ArrayUtilities.size(multiArray));
    }
}
