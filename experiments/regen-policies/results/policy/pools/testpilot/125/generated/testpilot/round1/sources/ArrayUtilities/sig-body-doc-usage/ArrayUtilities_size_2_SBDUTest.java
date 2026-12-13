package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_size_2_SBDUTest {

    @Test
    public void testSize() {
        // null should return 0
        assertEquals("null array should have size 0", 0, ArrayUtilities.size(null));

        // empty primitive array
        int[] emptyInt = new int[0];
        assertEquals("empty int[] should have size 0", 0, ArrayUtilities.size(emptyInt));

        // non‑empty primitive array
        int[] ints = {1, 2, 3, 4, 5};
        assertEquals("int[] length should be reported correctly", ints.length, ArrayUtilities.size(ints));

        // empty object array
        String[] emptyStr = new String[0];
        assertEquals("empty String[] should have size 0", 0, ArrayUtilities.size(emptyStr));

        // non‑empty object array
        String[] strings = {"a", "b", "c"};
        assertEquals("String[] length should be reported correctly", strings.length, ArrayUtilities.size(strings));

        // multi‑dimensional array (outer dimension only)
        double[][] matrix = new double[3][4];
        assertEquals("double[][] outer length should be reported", matrix.length, ArrayUtilities.size(matrix));

        // verify that passing a non‑array object throws IllegalArgumentException
        try {
            ArrayUtilities.size("not an array");
            fail("Expected IllegalArgumentException when passing a non‑array object");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
