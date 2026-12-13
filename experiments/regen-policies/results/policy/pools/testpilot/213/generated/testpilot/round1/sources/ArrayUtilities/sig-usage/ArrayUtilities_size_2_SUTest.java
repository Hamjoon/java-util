package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_size_2_SUTest {

    @Test
    public void testSize() {
        // null should be reported as size 0
        assertEquals("null array should have size 0", 0, ArrayUtilities.size(null));

        // primitive int array
        int[] intArray = {1, 2, 3, 4, 5};
        assertEquals("int array length mismatch", intArray.length, ArrayUtilities.size(intArray));

        // primitive byte empty array
        byte[] emptyByteArray = new byte[0];
        assertEquals("empty byte array should have size 0", 0, ArrayUtilities.size(emptyByteArray));

        // object array
        String[] strArray = {"a", "b", "c"};
        assertEquals("String array length mismatch", strArray.length, ArrayUtilities.size(strArray));

        // mixed‑type object array
        Object[] mixedArray = {null, "text", 42, new Object()};
        assertEquals("mixed object array length mismatch", mixedArray.length, ArrayUtilities.size(mixedArray));
    }
}
