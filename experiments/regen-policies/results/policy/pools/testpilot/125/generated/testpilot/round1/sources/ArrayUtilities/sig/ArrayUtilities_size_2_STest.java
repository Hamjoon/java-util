package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_size_2_STest {

    @Test
    public void testSize() {
        // null should be reported as size 0
        assertEquals("null array should have size 0", 0, ArrayUtilities.size(null));

        // primitive int array
        int[] intArray = {1, 2, 3};
        assertEquals("int array length 3", 3, ArrayUtilities.size(intArray));

        // empty primitive array
        double[] emptyDoubleArray = new double[0];
        assertEquals("empty double array length 0", 0, ArrayUtilities.size(emptyDoubleArray));

        // object array
        String[] strArray = {"a", "b", "c", "d"};
        assertEquals("String array length 4", 4, ArrayUtilities.size(strArray));

        // multi‑dimensional array – size is the length of the first dimension only
        int[][] multiArray = new int[5][10];
        assertEquals("2‑D int array first dimension length 5", 5, ArrayUtilities.size(multiArray));

        // array of null elements – still counts the slots
        Object[] nullElements = new Object[2];
        assertEquals("Object array with null elements length 2", 2, ArrayUtilities.size(nullElements));
    }
}
