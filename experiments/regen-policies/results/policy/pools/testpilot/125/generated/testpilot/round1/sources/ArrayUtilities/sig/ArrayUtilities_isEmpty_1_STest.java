package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_isEmpty_1_STest {

    @Test
    public void testIsEmpty() {
        // null reference is considered empty
        assertTrue(ArrayUtilities.isEmpty(null));

        // empty primitive array
        assertTrue(ArrayUtilities.isEmpty(new int[0]));

        // empty object array
        assertTrue(ArrayUtilities.isEmpty(new String[0]));

        // non‑empty primitive array
        assertFalse(ArrayUtilities.isEmpty(new int[]{1, 2, 3}));

        // non‑empty object array (even if it contains only null elements)
        assertFalse(ArrayUtilities.isEmpty(new Object[]{null}));

        // empty multi‑dimensional array (first dimension length is 0)
        assertTrue(ArrayUtilities.isEmpty(new int[0][0]));

        // multi‑dimensional array with a non‑zero first dimension is not empty
        assertFalse(ArrayUtilities.isEmpty(new int[1][0]));
    }
}
