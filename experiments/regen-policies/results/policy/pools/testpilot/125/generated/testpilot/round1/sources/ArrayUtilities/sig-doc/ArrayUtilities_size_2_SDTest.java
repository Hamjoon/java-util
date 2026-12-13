package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_size_2_SDTest {

    @Test
    public void testSize() {
        // Null array should return 0
        assertEquals("Null array should have size 0", 0, ArrayUtilities.size(null));

        // Primitive int array
        int[] intArray = {1, 2, 3, 4};
        assertEquals("int[] length should be reported correctly", 4, ArrayUtilities.size(intArray));

        // Primitive double array
        double[] doubleArray = {0.1, 0.2, 0.3};
        assertEquals("double[] length should be reported correctly", 3, ArrayUtilities.size(doubleArray));

        // Object array (String[])
        String[] stringArray = {"a", "b", "c"};
        assertEquals("String[] length should be reported correctly", 3, ArrayUtilities.size(stringArray));

        // Mixed Object array containing another array, a String and a null element
        Object[] mixedArray = new Object[] { new int[]{5, 6}, "x", null };
        assertEquals("Object[] length should be reported correctly", 3, ArrayUtilities.size(mixedArray));
    }
}
