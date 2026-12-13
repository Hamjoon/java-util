package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;

import static org.junit.Assert.*;

public class ArrayUtilities_isEmpty_1_SUTest {

    @Test
    public void testIsEmpty() {
        // null reference should be considered empty
        assertTrue("null should be empty", ArrayUtilities.isEmpty(null));

        // Empty primitive array
        assertTrue("empty int[] should be empty", ArrayUtilities.isEmpty(new int[0]));

        // Empty object array
        assertTrue("empty String[] should be empty", ArrayUtilities.isEmpty(new String[0]));

        // Constant empty object array provided by the utility class
        assertTrue("ArrayUtilities.EMPTY_OBJECT_ARRAY should be empty",
                ArrayUtilities.isEmpty(ArrayUtilities.EMPTY_OBJECT_ARRAY));

        // Non‑empty primitive array
        assertFalse("non‑empty int[] should not be empty", ArrayUtilities.isEmpty(new int[]{1, 2, 3}));

        // Non‑empty object array
        assertFalse("non‑empty String[] should not be empty", ArrayUtilities.isEmpty(new String[]{"a", "b"}));

        // Passing a non‑array object should throw IllegalArgumentException
        assertThrows("non‑array object should cause IllegalArgumentException",
                IllegalArgumentException.class,
                () -> ArrayUtilities.isEmpty(new Object()));
    }
}
