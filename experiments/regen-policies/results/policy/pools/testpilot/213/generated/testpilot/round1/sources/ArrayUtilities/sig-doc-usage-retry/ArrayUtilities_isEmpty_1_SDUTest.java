package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_isEmpty_1_SDUTest {

    @Test
    public void testIsEmpty() {
        // null should be considered empty
        assertTrue("null array should be empty", ArrayUtilities.isEmpty(null));

        // empty primitive arrays
        assertTrue("empty int[] should be empty", ArrayUtilities.isEmpty(new int[0]));
        assertTrue("empty double[] should be empty", ArrayUtilities.isEmpty(new double[0]));
        assertTrue("empty boolean[] should be empty", ArrayUtilities.isEmpty(new boolean[0]));

        // empty object arrays
        assertTrue("empty Object[] should be empty", ArrayUtilities.isEmpty(new Object[0]));
        assertTrue("empty String[] should be empty", ArrayUtilities.isEmpty(new String[0]));

        // non‑empty primitive arrays
        assertFalse("non‑empty int[] should not be empty", ArrayUtilities.isEmpty(new int[]{1, 2}));
        assertFalse("non‑empty double[] should not be empty", ArrayUtilities.isEmpty(new double[]{0.0}));

        // non‑empty object arrays
        assertFalse("non‑empty Object[] should not be empty", ArrayUtilities.isEmpty(new Object[]{null}));
        assertFalse("non‑empty String[] should not be empty", ArrayUtilities.isEmpty(new String[]{"a"}));

        // multi‑dimensional arrays (empty outer dimension)
        assertTrue("empty int[][] should be empty", ArrayUtilities.isEmpty(new int[0][]));
        // multi‑dimensional arrays (non‑empty outer dimension)
        assertFalse("non‑empty int[][] should not be empty", ArrayUtilities.isEmpty(new int[][]{{1, 2}}));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testIsEmptyWithNonArrayObject() {
        // non‑array objects cause IllegalArgumentException according to current implementation
        ArrayUtilities.isEmpty("not an array");
    }
}
