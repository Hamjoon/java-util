package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_isEmpty_1_SDTest {

    @Test
    public void testIsEmpty() {
        // null should be considered empty
        assertTrue("null should be empty", ArrayUtilities.isEmpty(null));

        // empty primitive array
        assertTrue("empty int[] should be empty", ArrayUtilities.isEmpty(new int[0]));

        // empty object array
        assertTrue("empty String[] should be empty", ArrayUtilities.isEmpty(new String[0]));

        // non‑empty primitive array
        assertFalse("non‑empty int[] should not be empty", ArrayUtilities.isEmpty(new int[]{1, 2, 3}));

        // non‑empty object array
        assertFalse("non‑empty String[] should not be empty", ArrayUtilities.isEmpty(new String[]{"a"}));

        // array with null elements but length > 0 is not empty
        String[] withNulls = new String[]{null, null};
        assertFalse("array with null elements but length > 0 should not be empty", ArrayUtilities.isEmpty(withNulls));

        // multi‑dimensional empty array
        assertTrue("empty int[][] should be empty", ArrayUtilities.isEmpty(new int[0][0]));

        // a non‑array object should cause IllegalArgumentException
        try {
            ArrayUtilities.isEmpty(new Object());
            fail("Expected IllegalArgumentException for non‑array argument");
        } catch (IllegalArgumentException expected) {
            // expected exception – test passes
        }
    }
}
