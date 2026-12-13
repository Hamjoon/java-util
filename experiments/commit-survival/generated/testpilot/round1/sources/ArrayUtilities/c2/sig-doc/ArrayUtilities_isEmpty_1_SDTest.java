package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_isEmpty_1_SDTest {

    @Test
    public void testIsEmpty() {
        // null reference should be considered empty
        assertTrue("null should be empty", ArrayUtilities.isEmpty(null));

        // empty primitive array
        assertTrue("empty int[] should be empty", ArrayUtilities.isEmpty(new int[0]));

        // empty object array
        assertTrue("empty String[] should be empty", ArrayUtilities.isEmpty(new String[0]));

        // non‑empty primitive array
        assertFalse("non‑empty int[] should not be empty", ArrayUtilities.isEmpty(new int[]{1, 2, 3}));

        // non‑empty object array
        assertFalse("non‑empty Object[] should not be empty", ArrayUtilities.isEmpty(new Object[]{"a", "b"}));

        // multi‑dimensional empty array (first dimension length 0)
        assertTrue("empty int[0][0] should be empty", ArrayUtilities.isEmpty(new int[0][0]));

        // a non‑array object should be reported as not empty (the method is null‑safe)
        assertFalse("non‑array object should not be empty", ArrayUtilities.isEmpty(new Object()));
    }
}
