package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_size_2_STest {

    @Test
    public void testSize() {
        // null should be reported as size 0
        assertEquals(0, ArrayUtilities.size(null));

        // primitive int array
        int[] intArray = {1, 2, 3, 4, 5};
        assertEquals(intArray.length, ArrayUtilities.size(intArray));

        // primitive boolean array
        boolean[] boolArray = {true, false, true};
        assertEquals(boolArray.length, ArrayUtilities.size(boolArray));

        // object array
        String[] strArray = {"a", "b", "c", "d"};
        assertEquals(strArray.length, ArrayUtilities.size(strArray));

        // non‑array object should throw IllegalArgumentException (current implementation behavior)
        Object notAnArray = "just a string";
        assertThrows(IllegalArgumentException.class,
                () -> ArrayUtilities.size(notAnArray));
    }
}
