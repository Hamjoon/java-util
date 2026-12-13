package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_isEmpty_1_SBUTest {

    @Test
    public void testIsEmpty() {
        // null reference is considered empty
        assertTrue(ArrayUtilities.isEmpty(null));

        // empty primitive arrays
        assertTrue(ArrayUtilities.isEmpty(new int[0]));
        assertTrue(ArrayUtilities.isEmpty(new byte[0]));
        assertTrue(ArrayUtilities.isEmpty(new boolean[0]));

        // empty object array
        assertTrue(ArrayUtilities.isEmpty(new String[0]));

        // non‑empty arrays should not be reported as empty
        assertFalse(ArrayUtilities.isEmpty(new int[]{1, 2, 3}));
        assertFalse(ArrayUtilities.isEmpty(new String[]{"a"}));

        // passing a non‑array object must result in IllegalArgumentException
        try {
            ArrayUtilities.isEmpty(new Object());
            fail("Expected IllegalArgumentException when a non‑array argument is supplied");
        } catch (IllegalArgumentException expected) {
            // exception is expected – test passes
        }
    }
}
