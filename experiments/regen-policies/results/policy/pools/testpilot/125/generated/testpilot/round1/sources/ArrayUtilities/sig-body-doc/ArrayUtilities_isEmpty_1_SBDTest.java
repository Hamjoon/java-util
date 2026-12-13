package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_isEmpty_1_SBDTest {

    @Test
    public void testIsEmpty() {
        // null should be considered empty
        assertTrue("null should be empty", ArrayUtilities.isEmpty(null));

        // empty primitive array
        assertTrue("empty int[] should be empty", ArrayUtilities.isEmpty(new int[0]));

        // empty object array
        assertTrue("empty String[] should be empty", ArrayUtilities.isEmpty(new String[0]));

        // non‑empty primitive array
        assertFalse("int[]{1,2} should not be empty", ArrayUtilities.isEmpty(new int[]{1, 2}));

        // non‑empty object array
        assertFalse("Object[]{new Object()} should not be empty", ArrayUtilities.isEmpty(new Object[]{new Object()}));

        // empty multi‑dimensional array (first dimension length is 0)
        assertTrue("empty int[0][0] should be empty", ArrayUtilities.isEmpty(new int[0][0]));

        // passing a non‑array should throw IllegalArgumentException
        try {
            ArrayUtilities.isEmpty("not an array");
            fail("Expected IllegalArgumentException when passing a non‑array object");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
