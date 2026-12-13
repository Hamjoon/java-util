package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_size_2_SDTest {

    @Test
    public void testSize() {
        // null should yield size 0
        assertEquals("null array should have size 0", 0, ArrayUtilities.size(null));

        // empty primitive array
        int[] emptyIntArray = new int[0];
        assertEquals("empty int[] should have size 0", 0, ArrayUtilities.size(emptyIntArray));

        // non‑empty primitive array
        int[] intArray = new int[] {1, 2, 3, 4};
        assertEquals("int[] length should be reported correctly", 4, ArrayUtilities.size(intArray));

        // empty object array
        String[] emptyStringArray = new String[0];
        assertEquals("empty String[] should have size 0", 0, ArrayUtilities.size(emptyStringArray));

        // non‑empty object array
        String[] stringArray = new String[] {"a", "b", "c"};
        assertEquals("String[] length should be reported correctly", 3, ArrayUtilities.size(stringArray));

        // multi‑dimensional array – size is the length of the first dimension
        int[][] multiDimArray = new int[5][10];
        assertEquals("first dimension of int[][] should be reported", 5, ArrayUtilities.size(multiDimArray));

        // non‑array object should be treated as size 0 (the implementation returns 0 for non‑arrays)
        Object notAnArray = new Object();
        assertEquals("non‑array object should have size 0", 0, ArrayUtilities.size(notAnArray));
    }
}
