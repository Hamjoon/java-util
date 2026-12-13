package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_isEmpty_1_SBDTest {

    @Test
    public void testIsEmpty() {
        // null should be considered empty
        assertTrue(ArrayUtilities.isEmpty(null));

        // empty primitive array
        int[] emptyInt = new int[0];
        assertTrue(ArrayUtilities.isEmpty(emptyInt));

        // empty object array
        String[] emptyStr = new String[0];
        assertTrue(ArrayUtilities.isEmpty(emptyStr));

        // non‑empty primitive array
        int[] nonEmptyInt = new int[]{1, 2, 3};
        assertFalse(ArrayUtilities.isEmpty(nonEmptyInt));

        // non‑empty object array
        String[] nonEmptyStr = new String[]{"a"};
        assertFalse(ArrayUtilities.isEmpty(nonEmptyStr));

        // empty multi‑dimensional array (first dimension length is 0)
        int[][] empty2D = new int[0][5];
        assertTrue(ArrayUtilities.isEmpty(empty2D));

        // passing a non‑array argument should throw IllegalArgumentException
        try {
            ArrayUtilities.isEmpty("not an array");
            fail("Expected IllegalArgumentException for non‑array argument");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
