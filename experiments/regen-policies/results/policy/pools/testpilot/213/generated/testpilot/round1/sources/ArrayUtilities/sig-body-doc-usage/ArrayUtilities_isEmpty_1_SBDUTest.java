package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;

import static org.junit.Assert.*;

public class ArrayUtilities_isEmpty_1_SBDUTest {

    @Test
    public void testIsEmpty() {
        // null reference should be considered empty
        assertTrue("null should be empty", ArrayUtilities.isEmpty(null));

        // Empty primitive arrays
        assertTrue("int[0] should be empty", ArrayUtilities.isEmpty(new int[0]));
        assertTrue("byte[0] should be empty", ArrayUtilities.isEmpty(new byte[0]));
        assertTrue("boolean[0] should be empty", ArrayUtilities.isEmpty(new boolean[0]));

        // Empty object arrays
        assertTrue("Object[0] should be empty", ArrayUtilities.isEmpty(new Object[0]));
        assertTrue("String[0] should be empty", ArrayUtilities.isEmpty(new String[0]));

        // Non‑empty arrays
        assertFalse("int[1] should not be empty", ArrayUtilities.isEmpty(new int[]{42}));
        assertFalse("String[1] should not be empty", ArrayUtilities.isEmpty(new String[]{"hello"}));
        assertFalse("Object[2] should not be empty", ArrayUtilities.isEmpty(new Object[]{new Object(), new Object()}));

        // Multi‑dimensional empty array (first dimension length 0)
        int[][] empty2d = new int[0][0];
        assertTrue("int[0][0] should be empty", ArrayUtilities.isEmpty(empty2d));

        // Multi‑dimensional non‑empty array (first dimension length > 0)
        int[][] nonEmpty2d = new int[1][0];
        assertFalse("int[1][0] should not be empty", ArrayUtilities.isEmpty(nonEmpty2d));

        // Passing a non‑array object should throw IllegalArgumentException
        try {
            ArrayUtilities.isEmpty(new Object());
            fail("Expected IllegalArgumentException when passing a non‑array object");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
