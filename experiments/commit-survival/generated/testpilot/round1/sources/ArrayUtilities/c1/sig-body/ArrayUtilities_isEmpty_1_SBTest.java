package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_isEmpty_1_SBTest {

    @Test
    public void testIsEmpty() {
        // null should be considered empty
        assertTrue(ArrayUtilities.isEmpty(null));

        // empty primitive array
        int[] emptyInt = new int[0];
        assertTrue(ArrayUtilities.isEmpty(emptyInt));

        // non‑empty primitive array
        int[] intArr = new int[]{1, 2, 3};
        assertFalse(ArrayUtilities.isEmpty(intArr));

        // empty object array
        String[] emptyStr = new String[0];
        assertTrue(ArrayUtilities.isEmpty(emptyStr));

        // non‑empty object array
        String[] strArr = new String[]{"a"};
        assertFalse(ArrayUtilities.isEmpty(strArr));

        // passing a non‑array should throw IllegalArgumentException
        try {
            ArrayUtilities.isEmpty("not an array");
            fail("Expected IllegalArgumentException when argument is not an array");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
