package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_size_2_SBDUTest {

    @Test
    public void testSize() {
        // null should return 0
        assertEquals(0, ArrayUtilities.size(null));

        // primitive int array
        int[] intArray = {1, 2, 3};
        assertEquals(3, ArrayUtilities.size(intArray));

        // empty object array
        String[] emptyStringArray = {};
        assertEquals(0, ArrayUtilities.size(emptyStringArray));

        // multi‑dimensional array (outer length)
        double[][] multiArray = {
                {1.0, 2.0},
                {3.0, 4.0},
                {5.0, 6.0}
        };
        assertEquals(3, ArrayUtilities.size(multiArray));

        // non‑array argument should throw IllegalArgumentException
        try {
            ArrayUtilities.size("not an array");
            fail("Expected IllegalArgumentException for non‑array argument");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
