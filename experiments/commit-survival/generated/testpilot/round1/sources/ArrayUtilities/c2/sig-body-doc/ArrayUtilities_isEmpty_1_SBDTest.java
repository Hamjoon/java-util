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

        // non‑empty primitive array
        int[] nonEmptyInt = new int[]{1, 2, 3};
        assertFalse(ArrayUtilities.isEmpty(nonEmptyInt));

        // empty object array
        String[] emptyStr = new String[0];
        assertTrue(ArrayUtilities.isEmpty(emptyStr));

        // non‑empty object array
        String[] nonEmptyStr = new String[]{"a"};
        assertFalse(ArrayUtilities.isEmpty(nonEmptyStr));

        // empty boolean primitive array
        boolean[] emptyBool = new boolean[0];
        assertTrue(ArrayUtilities.isEmpty(emptyBool));

        // non‑array argument should throw IllegalArgumentException
        try {
            ArrayUtilities.isEmpty("not an array");
            fail("Expected IllegalArgumentException for non‑array input");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
