package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_size_2_STest {

    @Test
    public void testSize() {
        // Primitive int array
        int[] intArray = {1, 2, 3, 4};
        assertEquals(4, ArrayUtilities.size(intArray));

        // Object array
        String[] strArray = {"a", "b"};
        assertEquals(2, ArrayUtilities.size(strArray));

        // Empty primitive array
        double[] emptyArray = new double[0];
        assertEquals(0, ArrayUtilities.size(emptyArray));

        // Null input should be treated as size 0
        assertEquals(0, ArrayUtilities.size(null));

        // Non‑array input must cause an IllegalArgumentException
        try {
            ArrayUtilities.size(new Object());
            fail("Expected IllegalArgumentException for non‑array input");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
