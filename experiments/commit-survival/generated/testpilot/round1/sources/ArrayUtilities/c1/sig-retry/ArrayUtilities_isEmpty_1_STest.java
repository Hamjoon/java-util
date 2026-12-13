package com.cedarsoftware.util;

import org.junit.Test;

import static org.junit.Assert.*;

public class ArrayUtilities_isEmpty_1_STest {

    @Test
    public void testIsEmpty() {
        // null reference is considered empty
        assertTrue(ArrayUtilities.isEmpty(null));

        // empty Object array
        assertTrue(ArrayUtilities.isEmpty(new Object[0]));
        // non‑empty Object array
        assertFalse(ArrayUtilities.isEmpty(new Object[]{"element"}));

        // empty primitive arrays
        assertTrue(ArrayUtilities.isEmpty(new int[0]));
        assertTrue(ArrayUtilities.isEmpty(new byte[0]));
        assertTrue(ArrayUtilities.isEmpty(new boolean[0]));

        // non‑empty primitive arrays
        assertFalse(ArrayUtilities.isEmpty(new int[]{1, 2, 3}));
        assertFalse(ArrayUtilities.isEmpty(new byte[]{0x1}));
        assertFalse(ArrayUtilities.isEmpty(new boolean[]{true}));

        // a non‑array object should cause an IllegalArgumentException
        assertThrows(IllegalArgumentException.class,
                () -> ArrayUtilities.isEmpty("not an array"));
    }
}
