package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_isEmpty_1_SDTest {

    @Test
    public void testIsEmpty() {
        // null should be considered empty
        assertTrue(ArrayUtilities.isEmpty(null));

        // empty primitive and object arrays should be considered empty
        assertTrue(ArrayUtilities.isEmpty(new int[0]));
        assertTrue(ArrayUtilities.isEmpty(new long[0]));
        assertTrue(ArrayUtilities.isEmpty(new String[0]));
        assertTrue(ArrayUtilities.isEmpty(new Object[0]));

        // multi‑dimensional empty array (first dimension length is 0) should be empty
        assertTrue(ArrayUtilities.isEmpty(new int[0][0]));

        // non‑empty arrays should not be considered empty
        assertFalse(ArrayUtilities.isEmpty(new int[]{1, 2, 3}));
        assertFalse(ArrayUtilities.isEmpty(new String[]{"a", "b"}));

        // non‑array objects should throw IllegalArgumentException
        assertThrows(IllegalArgumentException.class,
                () -> ArrayUtilities.isEmpty("not an array"));
        assertThrows(IllegalArgumentException.class,
                () -> ArrayUtilities.isEmpty(new java.util.ArrayList<>()));
    }
}
