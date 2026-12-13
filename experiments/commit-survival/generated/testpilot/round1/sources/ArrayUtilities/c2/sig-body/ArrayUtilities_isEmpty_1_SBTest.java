package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_isEmpty_1_SBTest {

    @Test
    public void testIsEmpty() {
        // null reference is considered empty
        assertTrue(ArrayUtilities.isEmpty(null));

        // empty primitive array
        int[] emptyInt = new int[0];
        assertTrue(ArrayUtilities.isEmpty(emptyInt));

        // empty object array
        String[] emptyStr = new String[0];
        assertTrue(ArrayUtilities.isEmpty(emptyStr));

        // non‑empty primitive array
        int[] intArr = {1, 2, 3};
        assertFalse(ArrayUtilities.isEmpty(intArr));

        // non‑empty object array
        String[] strArr = {"a"};
        assertFalse(ArrayUtilities.isEmpty(strArr));

        // empty multi‑dimensional array (first dimension length is 0)
        int[][] empty2D = new int[0][];
        assertTrue(ArrayUtilities.isEmpty(empty2D));

        // passing a non‑array object should throw IllegalArgumentException
        try {
            ArrayUtilities.isEmpty("not an array");
            fail("Expected IllegalArgumentException for non‑array argument");
        } catch (IllegalArgumentException expected) {
            // expected path – test passes
        }
    }
}
